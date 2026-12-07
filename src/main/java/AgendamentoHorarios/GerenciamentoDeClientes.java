package AgendamentoHorarios;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

public class GerenciaDeHorarios implements MinhaCentralDeClientes {

    private static final String ARQUIVO = "clientes.txt";

    private final List<Cliente> clientes = new ArrayList<>();

    public GerenciaDeHorarios() {
        carregar(); // recupera os clientes gravados da última execução
    }

    // ---------- Persistência ----------

    private void carregar() {
        File arquivo = new File(ARQUIVO);
        if (!arquivo.exists()) {
            return; // primeira execução: ainda não há arquivo
        }

        try (BufferedReader br = new BufferedReader(
                new FileReader(arquivo, StandardCharsets.UTF_8))) {
            String linha;
            while ((linha = br.readLine()) != null) {
                String[] p = linha.split(";", -1); // -1 mantém campos vazios
                if (p.length == 5) {
                    clientes.add(new Cliente(p[0], p[1], p[2], p[3], p[4]));
                }
            }
        } catch (IOException e) {
            mostrar("Erro ao ler o arquivo: " + e.getMessage());
        }
    }

    private void salvar() {
        try (BufferedWriter bw = new BufferedWriter(
                new FileWriter(ARQUIVO, StandardCharsets.UTF_8))) {
            for (Cliente c : clientes) {
                bw.write(limpar(c.getNome()) + ";" + limpar(c.getCpf()) + ";"
                        + limpar(c.getTelefone()) + ";" + limpar(c.getEmail()) + ";"
                        + limpar(c.getEndereco()));
                bw.newLine();
            }
        } catch (IOException e) {
            mostrar("Erro ao gravar o arquivo: " + e.getMessage());
        }
    }

    // ";" é o separador, então não pode aparecer dentro de um campo
    private static String limpar(String texto) {
        return texto.replace(";", ",");
    }

    // ---------- Interface ----------

    @Override
    public void cadastrarCliente(Cliente cliente) throws ClienteJaExisteException {
        for (Cliente c : clientes) {
            if (c.getCpf().equals(cliente.getCpf())) {
                throw new ClienteJaExisteException("Já existe um cliente com esse CPF.");
            }
        }
        clientes.add(cliente);
        salvar();
    }

    @Override
    public void removerCliente(String nome, String cpf) throws ClienteNaoExisteException {
        Cliente c = buscar(nome, cpf);
        clientes.remove(c);
        salvar();
    }

    @Override
    public String procurarCliente(String nome, String cpf) throws ClienteNaoExisteException {
        return buscar(nome, cpf).toString();
    }

    @Override
    public String procurarTelefoneCliente(String nome, String cpf) throws ClienteNaoExisteException {
        return buscar(nome, cpf).getTelefone();
    }

    @Override
    public String procurarEmailCliente(String nome, String cpf) throws ClienteNaoExisteException {
        return buscar(nome, cpf).getEmail();
    }

    @Override
    public String procurarEnderecoCliente(String nome, String cpf) throws ClienteNaoExisteException {
        return buscar(nome, cpf).getEndereco();
    }

    private Cliente buscar(String nome, String cpf) throws ClienteNaoExisteException {
        for (Cliente c : clientes) {
            if (c.getCpf().equals(cpf) && c.getNome().equalsIgnoreCase(nome)) {
                return c;
            }
        }
        throw new ClienteNaoExisteException("Cliente não encontrado.");
    }

    // ---------- Interface com o usuário ----------

    private static String ler(String mensagem) {
        String texto = JOptionPane.showInputDialog(mensagem);
        return texto == null ? "" : texto.trim();
    }

    private static void mostrar(String mensagem) {
        JOptionPane.showMessageDialog(null, mensagem);
    }

    public static void main(String[] args) {
        GerenciaDeHorarios central = new GerenciaDeHorarios();
        boolean keep = true;

        while (keep) {
            String opt = ler("1. Cadastrar cliente\n2. Remover cliente\n"
                    + "3. Procurar cliente\n4. Ver telefone\n5. Ver e-mail\n"
                    + "6. Ver endereço\n7. Sair");
            try {
                switch (opt) {
                    case "1":
                        String nome = ler("Nome:");
                        String cpf = ler("CPF:");
                        if (nome.isEmpty() || cpf.isEmpty()) {
                            mostrar("Nome e CPF são obrigatórios.");
                            break;
                        }
                        central.cadastrarCliente(new Cliente(nome, cpf,
                                ler("Telefone:"), ler("E-mail:"), ler("Endereço:")));
                        mostrar("Cliente cadastrado!");
                        break;
                    case "2":
                        central.removerCliente(ler("Nome:"), ler("CPF:"));
                        mostrar("Cliente removido!");
                        break;
                    case "3":
                        mostrar(central.procurarCliente(ler("Nome:"), ler("CPF:")));
                        break;
                    case "4":
                        mostrar(central.procurarTelefoneCliente(ler("Nome:"), ler("CPF:")));
                        break;
                    case "5":
                        mostrar(central.procurarEmailCliente(ler("Nome:"), ler("CPF:")));
                        break;
                    case "6":
                        mostrar(central.procurarEnderecoCliente(ler("Nome:"), ler("CPF:")));
                        break;
                    case "7":
                    case "": // Cancelar ou vazio
                        keep = false;
                        break;
                    default:
                        mostrar("Opção inválida!");
                }
            } catch (ClienteJaExisteException | ClienteNaoExisteException e) {
                mostrar(e.getMessage());
            }
        }
    }
}