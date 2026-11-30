package AgendamentoHorarios;

public class ClienteJaExisteException extends Exception {
    public ClienteJaExisteException(String message) {
        super("Cliente ja cadastrado");
    }
}
