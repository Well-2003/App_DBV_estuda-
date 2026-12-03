package com.dbv.estudamais.data

import androidx.room.withTransaction
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.flow.Flow
import java.util.Calendar

/** Onde a pessoa diz que está na hora de entrar ou se cadastrar. */
sealed class Local {
    /** Equipe que mantém o app, sem região nem clube. */
    data object EquipeDoApp : Local()
    /** Regional, ligado só a uma região. */
    data class DiretoriaRegional(val regiaoId: Long) : Local()
    /** Membro de um clube dentro de uma região. */
    data class NoClube(val regiaoId: Long, val clubeId: Long) : Local()
}

/** Contas, cadastro, aprovação, regiões e clubes. */
class ContaRepositorio(
    private val db: AppDatabase,
    private val sessao: Sessao,
    private val carga: Deferred<Unit>,
) {
    private val dao = db.usuarios()

    /** Acompanha um usuário no banco. */
    fun observar(id: Long): Flow<Usuario?> = dao.observar(id)
    /** Lista todas as regiões. */
    fun regioes(): Flow<List<Regiao>> = dao.regioes()
    /** Lista os clubes de uma região. */
    fun clubes(regiaoId: Long): Flow<List<Clube>> = dao.clubesDaRegiao(regiaoId)
    /** Lista os clubes com os dados da região, de uma região ou de todas. */
    fun clubesComRegiao(regiaoId: Long?): Flow<List<ClubeComRegiao>> = dao.clubesComRegiao(regiaoId)
    /** Lista os blocos de identificação do passaporte de um desbravador. */
    fun matriculas(usuarioId: Long): Flow<List<Matricula>> = dao.matriculas(usuarioId)

    /** Busca uma região pelo id. */
    suspend fun regiao(id: Long?): Regiao? = id?.let { dao.regiao(it) }
    /** Busca um clube pelo id. */
    suspend fun clube(id: Long?): Clube? = id?.let { dao.clube(it) }

    /** Espera a carga inicial terminar antes de qualquer acesso ao banco. */
    suspend fun existeAlgumUsuario(): Boolean {
        carga.await()
        return dao.contar() > 0
    }

    /** Primeira abertura: cria a conta dos desenvolvedores, já aprovada. */
    suspend fun criarDesenvolvedor(nome: String, senha: String): Usuario {
        carga.await()
        validarNomeESenha(nome, senha)
        val usuario = db.withTransaction {
            exigir(dao.contar() == 0) { "A conta de desenvolvedor já foi criada." }
            novoUsuario(nome, senha, Cargo.DESENVOLVEDOR, Situacao.APROVADO, null, null, null)
        }
        sessao.entrar(usuario.id)
        return usuario
    }

    /** Confere nome, senha e local e abre a sessão. */
    suspend fun entrar(nome: String, senha: String, local: Local): Usuario {
        carga.await()
        exigir(nome.isNotBlank() && senha.isNotEmpty()) { "Preencha nome e senha." }
        val usuario = when (local) {
            Local.EquipeDoApp -> dao.semClube(nome.trim(), Cargo.DESENVOLVEDOR, null)
            is Local.DiretoriaRegional -> dao.semClube(nome.trim(), Cargo.REGIONAL, local.regiaoId)
            is Local.NoClube -> dao.doClube(nome.trim(), local.clubeId)
        }
        // A mesma mensagem nos dois casos, para não revelar quais nomes existem
        exigir(usuario != null && Senha.confere(senha, usuario.sal, usuario.senhaHash)) {
            "Nome, senha ou local não conferem."
        }
        exigir(usuario!!.situacao != Situacao.RECUSADO) { "Seu cadastro foi recusado. Fale com a liderança do clube." }
        sessao.entrar(usuario.id)
        return usuario
    }

    /** Encerra a sessão. */
    fun sair() = sessao.sair()

    /** Todo cadastro novo começa pendente, esperando alguém acima aprovar. */
    suspend fun cadastrar(nome: String, senha: String, cargo: String, local: Local, classe: String?): Usuario {
        carga.await()
        validarNomeESenha(nome, senha)
        exigir(cargo != Cargo.DESENVOLVEDOR) { "Esse cargo não pode ser escolhido no cadastro." }
        val usuario = when (cargo) {
            Cargo.REGIONAL -> {
                exigir(local is Local.DiretoriaRegional) { "Escolha a região e a opção Diretoria regional." }
                val regiaoId = (local as Local.DiretoriaRegional).regiaoId
                exigir(dao.semClube(nome.trim(), Cargo.REGIONAL, regiaoId) == null) { "Já existe um regional com esse nome nesta região." }
                novoUsuario(nome, senha, cargo, Situacao.PENDENTE, regiaoId, null, null)
            }
            else -> {
                exigir(local is Local.NoClube) { "Escolha a região e o clube." }
                val noClube = local as Local.NoClube
                exigir(dao.doClube(nome.trim(), noClube.clubeId) == null) { "Já existe alguém com esse nome neste clube." }
                if (cargo == Cargo.DESBRAVADOR) exigir(classe != null) { "Escolha a sua classe." }
                novoUsuario(nome, senha, cargo, Situacao.PENDENTE, noClube.regiaoId, noClube.clubeId, classe)
            }
        }
        sessao.entrar(usuario.id)
        return usuario
    }

    /** Quem está acima na hierarquia aprova quem está abaixo, dentro da mesma região ou clube. */
    fun podeAprovar(aprovador: Usuario, alvo: Usuario): Boolean {
        if (aprovador.situacao != Situacao.APROVADO) return false
        if (aprovador.cargo == Cargo.SECRETARIA) return false
        if (nivel(aprovador.cargo) >= nivel(alvo.cargo)) return false
        return when (aprovador.cargo) {
            Cargo.DESENVOLVEDOR -> true
            Cargo.REGIONAL -> alvo.regiaoId == aprovador.regiaoId
            else -> alvo.clubeId == aprovador.clubeId
        }
    }

    /** Aprova um cadastro pendente. */
    suspend fun aprovar(aprovadorId: Long, alvoId: Long) = decidir(aprovadorId, alvoId, Situacao.APROVADO)

    /** Recusa um cadastro pendente. */
    suspend fun recusar(aprovadorId: Long, alvoId: Long) = decidir(aprovadorId, alvoId, Situacao.RECUSADO)

    /** Confere a permissão e grava a decisão sobre o cadastro. */
    private suspend fun decidir(aprovadorId: Long, alvoId: Long, situacao: String) = db.withTransaction {
        val aprovador = dao.porId(aprovadorId)
        val alvo = dao.porId(alvoId)
        exigir(aprovador != null && alvo != null) { "Cadastro não encontrado." }
        exigir(podeAprovar(aprovador!!, alvo!!)) { "Você não pode aprovar este cadastro." }
        exigir(alvo.situacao == Situacao.PENDENTE) { "Este cadastro já foi analisado." }
        dao.definirSituacao(alvo.id, situacao, aprovador.id)
        // Desbravador aceito ganha o bloco do ano no passaporte
        if (situacao == Situacao.APROVADO && alvo.cargo == Cargo.DESBRAVADOR && alvo.clubeId != null) {
            dao.inserirMatricula(Matricula(usuarioId = alvo.id, ano = anoAtual(), classe = alvo.classe ?: "Amigo", clubeId = alvo.clubeId))
        }
    }

    /** Lista os cadastros que este usuário pode aprovar. */
    fun pendentesPara(u: Usuario): Flow<List<Pessoa>> = when (u.cargo) {
        Cargo.DESENVOLVEDOR -> dao.pendentes(listOf(Cargo.REGIONAL, Cargo.DIRETOR), null, null)
        Cargo.REGIONAL -> dao.pendentes(listOf(Cargo.DIRETOR), null, u.regiaoId)
        Cargo.DIRETOR -> dao.pendentes(listOf(Cargo.INSTRUTOR, Cargo.SECRETARIA, Cargo.DESBRAVADOR), u.clubeId, null)
        else -> dao.pendentes(listOf(Cargo.DESBRAVADOR), u.clubeId, null)
    }

    /** Lista os membros aprovados de um clube nos cargos pedidos. */
    fun membros(clubeId: Long, cargos: List<String>): Flow<List<Pessoa>> = dao.aprovados(cargos, clubeId, null)

    /** Lista os regionais aprovados de todas as regiões. */
    fun regionais(): Flow<List<Pessoa>> = dao.aprovados(listOf(Cargo.REGIONAL), null, null)

    /** Cria uma região nova. Só o desenvolvedor pode. */
    suspend fun criarRegiao(autorId: Long, nome: String, numero: String, associacao: String) {
        val autor = dao.porId(autorId)
        exigir(autor?.cargo == Cargo.DESENVOLVEDOR) { "Só o desenvolvedor cadastra regiões." }
        exigir(nome.isNotBlank() && numero.isNotBlank() && associacao.isNotBlank()) { "Preencha nome, número e associação." }
        exigir(dao.contarRegioesComNome(nome.trim(), associacao.trim()) == 0) { "Já existe uma região com esse nome nesta associação." }
        dao.inserirRegiao(Regiao(nome = nome.trim(), numero = numero.trim(), associacao = associacao.trim().uppercase()))
    }

    /** Cria um clube na região do regional. */
    suspend fun criarClube(autorId: Long, nome: String) {
        val autor = dao.porId(autorId)
        exigir(autor?.cargo == Cargo.REGIONAL && autor.situacao == Situacao.APROVADO) { "Só o regional aprovado cadastra clubes." }
        val regiaoId = autor!!.regiaoId ?: throw ErroDeRegra("Regional sem região.")
        exigir(nome.isNotBlank()) { "Digite o nome do clube." }
        exigir(dao.contarClubesComNome(regiaoId, nome.trim()) == 0) { "Já existe um clube com esse nome na região." }
        dao.inserirClube(Clube(nome = nome.trim(), regiaoId = regiaoId))
    }

    /** A secretaria muda a classe do ano e o bloco do passaporte acompanha. */
    suspend fun definirClasse(secretariaId: Long, desbravadorId: Long, classe: String) = db.withTransaction {
        val secretaria = dao.porId(secretariaId)
        val desbravador = dao.porId(desbravadorId)
        exigir(secretaria?.cargo in listOf(Cargo.SECRETARIA, Cargo.DIRETOR)) { "Só a secretaria ou a diretoria alteram a classe." }
        exigir(desbravador != null && desbravador.clubeId == secretaria!!.clubeId) { "Desbravador de outro clube." }
        dao.definirClasse(desbravadorId, classe)
        val ano = anoAtual()
        val atual = dao.matricula(desbravadorId, ano)
        if (atual == null) dao.inserirMatricula(Matricula(usuarioId = desbravadorId, ano = ano, classe = classe, clubeId = desbravador!!.clubeId!!))
        else dao.atualizarMatricula(atual.copy(classe = classe))
    }

    /** Grava um usuário novo com sal próprio e o hash da senha. */
    private suspend fun novoUsuario(
        nome: String, senha: String, cargo: String, situacao: String,
        regiaoId: Long?, clubeId: Long?, classe: String?,
    ): Usuario {
        val sal = Senha.novoSal()
        val u = Usuario(
            nome = nome.trim(), senhaHash = Senha.hash(senha, sal), sal = sal,
            cargo = cargo, situacao = situacao, regiaoId = regiaoId, clubeId = clubeId, classe = classe,
        )
        return u.copy(id = dao.inserir(u))
    }

    /** Confere o tamanho mínimo do nome e da senha. */
    private fun validarNomeESenha(nome: String, senha: String) {
        exigir(nome.trim().length >= 3) { "O nome precisa ter pelo menos 3 letras." }
        exigir(senha.length >= 6) { "A senha precisa ter pelo menos 6 caracteres." }
    }

    companion object {
        /** Posição na hierarquia: quanto menor, mais alto o cargo. */
        fun nivel(cargo: String) = when (cargo) {
            Cargo.DESENVOLVEDOR -> 0
            Cargo.REGIONAL -> 1
            Cargo.DIRETOR -> 2
            Cargo.INSTRUTOR, Cargo.SECRETARIA -> 3
            else -> 4
        }

        /** Ano de hoje, usado nas matrículas e nos pedidos. */
        fun anoAtual() = Calendar.getInstance().get(Calendar.YEAR)
    }
}
