package controllers;

import models.Papel;
import models.Pessoa;
import models.Status;
import play.mvc.Before;
import play.mvc.Controller;

public class Secure extends Controller {

    @Before(unless = {"Pessoas.form", "Pessoas.salvar"})
    static void verificar() {
        if (logado() == null) {
            flash.error("Faça login para continuar.");
            Login.form();
        }
    }

    @Before(only = {"Turmas.form", "Turmas.salvar", "Turmas.remover", "Pessoas.listar"})
    static void verificarAdm() {
        Pessoa usuario = logado();
        if (usuario == null || usuario.papel != Papel.ADMINISTRADOR) {
            flash.error("Apenas para ADMs do sistema!");
            Application.index();
        }
    }

    // Devolve a pessoa logada (e ativa) ou null
    static Pessoa logado() {
        String id = session.get("usuarioLogado");
        if (id == null) {
            return null;
        }

        Pessoa pessoa = Pessoa.findById(Long.parseLong(id));
        if (pessoa == null || pessoa.status != Status.ATIVO) {
            session.clear();
            return null;
        }
        return pessoa;
    }
}