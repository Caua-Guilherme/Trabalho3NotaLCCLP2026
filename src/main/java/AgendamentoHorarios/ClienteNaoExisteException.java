package AgendamentoHorarios;

public class ClienteNaoExisteException extends Exception {
    public ClienteNaoExisteException(String message) {
        super("Cliente não encontrado");
    }
}
