$(function () {
    var $form = $('#filtro-form');
    var $busca = $('#busca');
    var $turma = $('#filtro-turma');
    var $resultado = $('#resultado');

    var timer = null;
    var ultimoPedido = 0;

    function atualizar() {
        var numero = ++ultimoPedido;

        $resultado.addClass('carregando');

        $.get($form.attr('action'), {
            termo: $busca.val(),
            turmaId: $turma.val()
        })
        .done(function (html) {
            // Ignora respostas antigas se já existe um pedido mais novo
            if (numero !== ultimoPedido) {
                return;
            }

            // Sessão expirada: o servidor devolveu uma página inteira (login/home)
            if (html.indexOf('<html') !== -1) {
                window.location.reload();
                return;
            }

            $resultado.html(html).removeClass('carregando');
        })
        .fail(function () {
            if (numero !== ultimoPedido) {
                return;
            }
            $resultado
                .removeClass('carregando')
                .html('<div class="empty-state"><p>Não foi possível carregar os alunos. Tente novamente.</p></div>');
        });
    }

    // Digitando: espera 300 ms parado antes de buscar
    $busca.on('input', function () {
        clearTimeout(timer);
        timer = setTimeout(atualizar, 300);
    });

    // Trocando a turma: busca na hora
    $turma.on('change', atualizar);

    // Botão Buscar / Enter: também usa AJAX
    $form.on('submit', function (evento) {
        evento.preventDefault();
        clearTimeout(timer);
        atualizar();
    });

    // Limpar: zera os filtros
    $('#btn-limpar').on('click', function (evento) {
        evento.preventDefault();
        $busca.val('');
        $turma.val('');
        atualizar();
    });
});