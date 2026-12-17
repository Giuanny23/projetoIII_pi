package controllers;

import models.Papel;
import models.Pessoa;
import models.Status;
import models.Turma;
import play.mvc.Controller;
import play.mvc.With;

import java.util.ArrayList;
import java.util.List;

@With(Secure.class)
public class Turmas extends Controller {

    public static void form() {
        render();
    }

    public static void salvar(Long id, Turma t) {
        validation.valid("t", t);

        // Nome repetido (ignora a própria turma na edição)
        if (!validation.hasError("t.nome")) {
            long outroId = id == null ? -1L : id;
            if (Turma.count("lower(nome) = ?1 and id <> ?2",
                    t.nome.trim().toLowerCase(), outroId) > 0) {
                validation.addError("t.nome", "Já existe uma turma com esse nome.");
            }
        }

        if (validation.hasErrors()) {
            t.id = id;
            renderTemplate("Turmas/form.html", t);
        }

        Turma turma = new Turma();
        if (id != null) {
            turma = Turma.findById(id);
            notFoundIfNull(turma);
        }
        turma.nome = t.nome.trim();
        turma.save();

        flash.success("Turma salva com sucesso!");
        listar(null);
    }

    // ADM vê todas; aluno vê só a própria turma
    public static void listar(String nome) {
        Pessoa logado = Secure.logado();
        List<Turma> turmas;

        if (logado.papel == Papel.ADMINISTRADOR) {
            if (nome == null || nome.trim().isEmpty()) {
                turmas = Turma.find("order by nome").fetch();
            } else {
                turmas = Turma.find("lower(nome) like ?1 order by nome",
                        "%" + nome.trim().toLowerCase() + "%").fetch();
            }
        } else {
            turmas = new ArrayList<Turma>();
            if (logado.turma != null) {
                turmas.add(logado.turma);
            }
        }

        render(turmas, nome);
    }

    public static void detalhar(Long id) {
        Turma turma = Turma.findById(id);
        notFoundIfNull(turma);

        Pessoa logado = Secure.logado();
        boolean minhaTurma = logado.turma != null && logado.turma.id.equals(turma.id);

        if (logado.papel != Papel.ADMINISTRADOR && !minhaTurma) {
            flash.error("Você só pode ver a sua própria turma.");
            listar(null);
        }

        List<Pessoa> lista = Pessoa.find(
                "turma = ?1 and status = ?2 and papel = ?3 order by nome",
                turma, Status.ATIVO, Papel.ALUNO).fetch();
        String nomeTurma = turma.nome;
        render(lista, nomeTurma);
    }

    public static void remover(Long id) {
        Turma turma = Turma.findById(id);
        notFoundIfNull(turma);

        // Qualquer aluno (inclusive removido) ainda aponta para a turma
        if (Pessoa.count("turma = ?1", turma) > 0) {
            flash.error("Não é possível remover: a turma possui alunos vinculados.");
            listar(null);
        }

        turma.delete();
        flash.success("Turma removida com sucesso!");
        listar(null);
    }
}
