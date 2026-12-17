package models;

import play.data.validation.MaxSize;
import play.data.validation.MinSize;
import play.data.validation.Required;
import play.db.jpa.Model;

import javax.persistence.Entity;

@Entity
public class Turma extends Model {

    @Required(message = "Informe o nome da turma.")
    @MinSize(value = 2, message = "O nome da turma deve ter pelo menos 2 caracteres.")
    @MaxSize(value = 60, message = "O nome da turma deve ter no máximo 60 caracteres.")
    public String nome;
}