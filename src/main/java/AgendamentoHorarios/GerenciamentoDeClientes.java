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

public class GerenciamentoDeClientes implements MinhaCentralDeClientes {

    private static final String ARQUIVO = "clientes.txt";

    private final List<Cliente> clientes = new ArrayList<>();

    public GerenciamentoDeClientes() {
        carregar();
    }



    private void carregar() {
        File arquivo = new File(ARQUIVO);
        if (!arquivo.exists()) {
            return;
        }

        try (BufferedReader br = new BufferedReader(
                new FileReader(arquivo, StandardCharsets.UTF_8))) {
            String linha;
            while ((linha = br.readLine()) != null) {
                String[] p = linha.split(";", -1);
                if (p.length != 5) {
                    continue;
                }
                List<Telefone> tels = new ArrayList<>();
                for (String t : p[2].split(",")) {
                    if (!t.trim().isEmpty()) {
                        tels.add(new Telefone(t.trim()));
                    }
                }
                Endereco end = Endereco.fromArquivo(p[4]);
                clientes.add(new Cliente(p[0], p[1], tels, end, p[3]));
            }
        } catch (IOException e) {
            mostrar("Erro ao ler o arquivo: " + e.getMessage());
        }
    }

    private void salvar() {
        try (BufferedWriter bw = new BufferedWriter(
                new FileWriter(ARQUIVO, StandardCharsets.UTF_8))) {
            for (Cliente c : clientes) {
                StringBuilder tels = new StringBuilder();
                for (Telefone t : c.getTelefones()) {
                    if (tels.length() > 0) {
                        tels.append(",");
                    }
                    tels.append(t.getNumero().replaceAll("[;|,]", " ").trim());
                }
                bw.write(limpar(c.getNome()) + ";" + c.getCPF() + ";"
                        + tels + ";" + limpar(c.getEmail()) + ";"
                        + c.getEndereco().toArquivo());
                bw.newLine();
            }
        } catch (IOException e) {
            mostrar("Erro ao gravar o arquivo: " + e.getMessage());
        }
    }

    private static String limpar(String s) {
        return s == null ? "" : s.replace(";", " ").trim();
    }



    @Override
    public void cadastrarCliente(Cliente cliente) throws ClienteJaExisteException {
        for (Cliente c : clientes) {
            if (c.getCPF().equals(cliente.getCPF())) {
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
        List<Telefone> tels = buscar(nome, cpf).getTelefones();
        if (tels.isEmpty()) {
            return "Nenhum telefone cadastrado.";
        }
        StringBuilder sb = new StringBuilder();
        for (Telefone t : tels) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(t.getNumero());
        }
        return sb.toString();
    }

    @Override
    public String procurarEmailCliente(String nome, String cpf) throws ClienteNaoExisteException {
        return buscar(nome, cpf).getEmail();
    }

    @Override
    public Endereco procurarEnderecoCliente(String nome, String cpf) throws ClienteNaoExisteException {
        return buscar(nome, cpf).getEndereco();
    }

    public Cliente buscar(String nome, String cpf) throws ClienteNaoExisteException {
        String cpfNormalizado = Cliente.normalizarCpf(cpf);
        for (Cliente c : clientes) {
            if (c.getCPF().equals(cpfNormalizado) && c.getNome().equalsIgnoreCase(nome)) {
                return c;
            }
        }
        throw new ClienteNaoExisteException("Cliente não encontrado.");
    }



    public Cliente buscarPorCpf(String cpf) throws ClienteNaoExisteException {
        String cpfNormalizado = Cliente.normalizarCpf(cpf);
        for (Cliente c : clientes) {
            if (c.getCPF().equals(cpfNormalizado)) {
                return c;
            }
        }
        throw new ClienteNaoExisteException("Cliente não encontrado.");
    }

    private static void mostrar(String mensagem) {
        JOptionPane.showMessageDialog(null, mensagem);
    }
}