package controllers;


import models.Papel;
import models.Pessoa;
import models.Status;
import models.Turma;
import play.mvc.Controller;
import play.mvc.With;

import java.util.List;
import java.util.ArrayList;

@With(Secure.class)
public class Pessoas extends Controller {

    // Visitante (autocadastro) ou ADM. Aluno logado não cadastra outros.
    public static void form() {
        Pessoa logado = Secure.logado();
        if (logado != null && logado.papel != Papel.ADMINISTRADOR) {
            flash.error("Apenas administradores cadastram outros alunos.");
            Application.index();
        }

        List<Turma> lista = Turma.findAll();
        render(lista);
    }

    public static void salvar(Long id, Pessoa p) {
        Pessoa logado = Secure.logado();
        boolean adm = logado != null && logado.papel == Papel.ADMINISTRADOR;
        boolean edicao = id != null;

        // Permissões
        Pessoa alvo = null;
        if (edicao) {
            alvo = buscarPermitido(id);
        } else if (logado != null && !adm) {
            flash.error("Apenas administradores cadastram outros alunos.");
            Application.index();
        }

        boolean ehAluno = !edicao || alvo.papel == Papel.ALUNO;
        boolean trocaMatriculaTurma = !edicao || adm; // aluno não troca a própria matrícula/turma

        // Campos que o usuário não pode alterar vêm da conta atual
        if (!trocaMatriculaTurma) {
            p.matricula = alvo.matricula;
            p.turma = alvo.turma;
        }
        // Senha em branco na edição = manter a atual
        if (edicao && (p.senha == null || p.senha.isEmpty())) {
            p.senha = alvo.senha;
        }

        // Validação pelas anotações do model
        validation.valid("p", p);

        // Regras que dependem do banco
        long outroId = edicao ? id : -1L; // ignora a própria pessoa
        if (!validation.hasError("p.email")
                && Pessoa.count("lower(email) = ?1 and id <> ?2",
                p.email.trim().toLowerCase(), outroId) > 0) {
            validation.addError("p.email", "Este e-mail já está cadastrado.");
        }
        if (!validation.hasError("p.matricula")
                && Pessoa.count("matricula = ?1 and id <> ?2",
                p.matricula.trim(), outroId) > 0) {
            validation.addError("p.matricula", "Esta matrícula já está cadastrada.");
        }
        if (trocaMatriculaTurma && ehAluno && p.turma == null) {
            validation.addError("p.turma", "Selecione uma turma.");
        }

        if (validation.hasErrors()) {
            p.id = id;
            if (edicao) {
                p.papel = alvo.papel;
            }
            List<Turma> lista = Turma.findAll();
            renderTemplate("Pessoas/form.html", p, lista);
        }

        // Salvar (papel e status nunca vêm do formulário)
        Pessoa destino = edicao ? alvo : new Pessoa();
        destino.nome = p.nome.trim();
        destino.email = p.email.trim();
        destino.senha = p.senha;
        if (trocaMatriculaTurma) {
            destino.matricula = p.matricula.trim();
            if (ehAluno) {
                destino.turma = p.turma;
            }
        }
        destino.save();

        if (!edicao) {
            if (adm) {
                flash.success("Aluno cadastrado com sucesso!");
                listar(null, null);
            }
            flash.success("Cadastro concluído, realize o login!");
            Login.form();
        }

        flash.success("Dados atualizados com sucesso!");
        if (adm) {
            listar(null, null);
        }
        perfil();
    }

    public static void perfil() {
        Pessoa pessoa = Secure.logado();
        render(pessoa);
    }

   // Somente ADM (ver Secure.verificarAdm)
public static void listar(String termo, Long turmaId) {
    String consulta = "status = ?1 and papel = ?2";
    List<Object> params = new ArrayList<Object>();
    params.add(Status.ATIVO);
    params.add(Papel.ALUNO);

    if (termo != null && !termo.trim().isEmpty()) {
        consulta += " and lower(nome) like ?" + (params.size() + 1);
        params.add("%" + termo.trim().toLowerCase() + "%");
    }
    if (turmaId != null) {
        consulta += " and turma.id = ?" + (params.size() + 1);
        params.add(turmaId);
    }
    consulta += " order by nome";

    List<Pessoa> alunos = Pessoa.find(consulta, params.toArray()).fetch();

    // Pedido por AJAX: devolve só o pedaço da tabela
    if (request.isAjax()) {
        renderTemplate("Pessoas/tabela.html", alunos, termo, turmaId);
    }

    List<Turma> turmas = Turma.find("order by nome").fetch();
    render(alunos, turmas, termo, turmaId);
}
public static void editar(Long id) {
    Pessoa p = buscarPermitido(id);
    List<Turma> lista = Turma.findAll();
    renderTemplate("Pessoas/form.html", p, lista);
}

public static void remover(Long id) {
    Pessoa logado = Secure.logado();
    Pessoa alvo = buscarPermitido(id);

    if (alvo.papel == Papel.ADMINISTRADOR) {
        flash.error("Contas de administrador não podem ser removidas.");
        listar(null, null);
    }

    alvo.status = Status.INATIVO;
    alvo.save();

    // Aluno removeu a própria conta: encerra a sessão
    if (logado.id.equals(alvo.id)) {
        session.clear();
        flash.success("Sua conta foi removida.");
        Application.index();
    }

    flash.success("Cadastro removido com sucesso!");
    listar(null, null);
}

// Só deixa passar se a pessoa existir e o logado for ADM ou o próprio dono da conta
    private static Pessoa buscarPermitido(Long id) {
        Pessoa logado = Secure.logado();
        if (logado == null) {
            Login.form();
        }

        Pessoa alvo = Pessoa.findById(id);
        notFoundIfNull(alvo);

        if (logado.papel != Papel.ADMINISTRADOR && !logado.id.equals(alvo.id)) {
            flash.error("Você não tem permissão para isso!");
            Application.index();
        }
        return alvo;
    }
}