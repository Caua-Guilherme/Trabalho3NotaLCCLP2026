package AgendamentoHorarios.UI;

import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.Dimension;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/** Caixas de diálogo (JOptionPane) usadas pelo menu. Cancelar um diálogo lança OperacaoCancelada. */
class Dialogos {

    static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");

    private static final String TITULO = "Agendamento de Horários";

    /** O usuário fechou ou cancelou um diálogo: a operação em andamento deve ser abandonada. */
    static class OperacaoCancelada extends RuntimeException {
        OperacaoCancelada() {
            super("Operação cancelada.", null, false, false);
        }
    }

    String texto(String pergunta) {
        String r = JOptionPane.showInputDialog(null, pergunta, TITULO, JOptionPane.QUESTION_MESSAGE);
        if (r == null) {
            throw new OperacaoCancelada();
        }
        return r.trim();
    }

    String textoObrigatorio(String pergunta) {
        String valor = texto(pergunta);
        while (valor.isEmpty()) {
            erro("Campo obrigatório.");
            valor = texto(pergunta);
        }
        return valor;
    }

    LocalDate data(String pergunta) {
        String sugestao = LocalDate.now().format(DATA);
        while (true) {
            Object r = JOptionPane.showInputDialog(null, pergunta + " (dd/mm/aaaa):", TITULO,
                    JOptionPane.QUESTION_MESSAGE, null, null, sugestao);
            if (r == null) {
                throw new OperacaoCancelada();
            }
            try {
                return LocalDate.parse(r.toString().trim(), DATA);
            } catch (DateTimeParseException e) {
                erro("Data inválida. Use o formato dd/mm/aaaa.");
            }
        }
    }

    boolean confirmar(String pergunta) {
        return JOptionPane.showConfirmDialog(null, pergunta, TITULO,
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    int escolherIndice(String pergunta, String[] rotulos) {
        Object r = JOptionPane.showInputDialog(null, pergunta, TITULO,
                JOptionPane.QUESTION_MESSAGE, null, rotulos, rotulos[0]);
        if (r == null) {
            throw new OperacaoCancelada();
        }
        for (int i = 0; i < rotulos.length; i++) {
            if (rotulos[i].equals(r)) {
                return i;
            }
        }
        throw new OperacaoCancelada();
    }

    <T> T escolher(String pergunta, List<T> itens, Function<T, String> rotulo) {
        List<String> rotulos = new ArrayList<>();
        for (T item : itens) {
            rotulos.add(rotulo.apply(item));
        }
        return itens.get(escolherIndice(pergunta, rotulos.toArray(new String[0])));
    }

    void info(String mensagem) {
        JOptionPane.showMessageDialog(null, mensagem, TITULO, JOptionPane.INFORMATION_MESSAGE);
    }

    void erro(String mensagem) {
        JOptionPane.showMessageDialog(null, mensagem, TITULO, JOptionPane.ERROR_MESSAGE);
    }

    /** Mostra um texto longo com barra de rolagem. */
    void mostrarTexto(String titulo, String conteudo) {
        JTextArea area = new JTextArea(conteudo);
        area.setEditable(false);
        JScrollPane rolagem = new JScrollPane(area);
        rolagem.setPreferredSize(new Dimension(420, 260));
        JOptionPane.showMessageDialog(null, rolagem, titulo, JOptionPane.PLAIN_MESSAGE);
    }
}
