package AgendamentoHorarios.Exceptions;

public class ClienteNaoExisteException extends Exception {
    public ClienteNaoExisteException(String message) {
        super("Cliente não encontrado");
    }
}
