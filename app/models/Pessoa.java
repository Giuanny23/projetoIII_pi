package models;

import play.data.validation.Email;
import play.data.validation.MaxSize;
import play.data.validation.MinSize;
import play.data.validation.Required;
import play.db.jpa.Model;

import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.ManyToOne;

@Entity
public class Pessoa extends Model {

    @Required(message = "Informe o nome completo.")
    @MinSize(value = 3, message = "O nome deve ter pelo menos 3 caracteres.")
    @MaxSize(value = 100, message = "O nome deve ter no máximo 100 caracteres.")
    public String nome;

    @Required(message = "Informe a senha.")
    @MinSize(value = 6, message = "A senha deve ter pelo menos 6 caracteres.")
    @MaxSize(value = 50, message = "A senha deve ter no máximo 50 caracteres.")
    public String senha;

    @Required(message = "Informe o e-mail.")
    @Email(message = "Informe um e-mail válido.")
    @MaxSize(value = 150, message = "O e-mail deve ter no máximo 150 caracteres.")
    public String email;

    @Required(message = "Informe a matrícula.")
    @MinSize(value = 4, message = "A matrícula deve ter pelo menos 4 caracteres.")
    @MaxSize(value = 20, message = "A matrícula deve ter no máximo 20 caracteres.")
    public String matricula;

    @Enumerated(EnumType.STRING)
    public Papel papel;

    @Enumerated(EnumType.STRING)
    public Status status;

    // Obrigatória só para alunos, então é conferida no controller
    @ManyToOne
    public Turma turma;

    public Pessoa() {
        this.papel = Papel.ALUNO;
        this.status = Status.ATIVO;
    }
}