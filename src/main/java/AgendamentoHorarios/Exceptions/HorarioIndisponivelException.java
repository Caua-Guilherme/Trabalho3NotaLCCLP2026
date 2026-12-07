package AgendamentoHorarios.Exceptions;

public class HorarioIndisponivelException extends Exception {
    public HorarioIndisponivelException(String mensagem) {
        super("Esse horario não está disponivel: ");
    }
}