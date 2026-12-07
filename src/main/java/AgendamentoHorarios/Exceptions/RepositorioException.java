package AgendamentoHorarios.Exceptions;

/** Erro de leitura/gravação na camada de persistência. A UI decide como exibir. */
public class RepositorioException extends RuntimeException {
    public RepositorioException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
