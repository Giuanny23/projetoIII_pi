package controllers;

import models.Papel;
import models.Pessoa;
import models.Status;
import play.data.validation.Required;
import play.mvc.Controller;

public class Login extends Controller {

    public static void form() {
        render();
    }

    public static void login(
            @Required(message = "Informe a matricula.") String matricula,
            @Required(message = "Informe a senha.") String senha) {

        session.clear();

        if (validation.hasErrors()) {
            flash.error(validation.errors().get(0).message());
            form();
        }

        Pessoa pessoa = Pessoa.find("lower(matricula) = ?1 and senha = ?2",
                matricula.trim().toLowerCase(), senha).first();

        if (pessoa == null) {
            flash.error("Credenciais inválidas!");
            form();
        }

        if (pessoa.status != Status.ATIVO) {
            flash.error("Sua conta está inativa. Procure a secretaria.");
            form();
        }

        if (pessoa.papel == Papel.ADMINISTRADOR) {
            session.put("adm", true);
        }
        session.put("usuarioLogado", pessoa.id);

        flash.success("Login realizado com sucesso!");
        Application.index();
    }

    public static void logout() {
        if (session.contains("usuarioLogado")) {
            flash.put("info", "Logout realizado com sucesso!");
        }

        session.clear();
        Application.index();
    }
}