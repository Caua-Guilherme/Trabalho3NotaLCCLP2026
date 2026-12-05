package AgendamentoHorarios;

import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

public class GerenciaDeHorarios implements MinhaCentralDeClientes{

    private final List<Cliente> clientes = new ArrayList<>();

    @Override
    public void cadastrarCliente(Cliente cliente)throws ClienteJaExisteException{
        for (Cliente c: clientes) {
            if (c.getCPF().equals(cliente.getCPF())){
                throw new ClienteJaExisteException("Já existe um cliente sobre esse CPF");
            }
        }
        clientes.add(cliente);
    }

    @Override
    public void removerCliente(String nome,String cpf)throws  ClienteNaoExisteException{
        Cliente c = buscar(nome, cpf);
        clientes.remove(c);
    }

    @Override
    public String procurarCliente(String nome, String cpf)throws  ClienteNaoExisteException{
        return buscar(nome, cpf).toString();
    }

    @Override
    public String procurarTelefoneCliente(String nome,String cpf)throws  ClienteNaoExisteException{
        return buscar(nome, cpf).getTelefones().toString();
    }

    @Override
    public String procurarEmailCliente(String nome, String cpf)throws  ClienteNaoExisteException{
        return buscar(nome, cpf).getEmail();
    }

    @Override
    public Endereco procurarEnderecoCliente(String nome, String cpf)throws  ClienteNaoExisteException{
        return buscar(nome, cpf).getEndereco();
    }

    private Cliente buscar(String nome, String cpf) throws ClienteNaoExisteException {
        for (Cliente c : clientes) {
            if (c.getCPF().equals(cpf) && c.getNome().equalsIgnoreCase(nome)) {
                return c;
            }
        }
        throw new ClienteNaoExisteException("Cliente não encontrado.");
    }

    private static String ler(String mensagem){
        String texto = JOptionPane.showInputDialog(mensagem);
        return texto == null ? "": texto.trim();
    }

    private static void mostrar(String mensagem){
        JOptionPane.showMessageDialog(null,mensagem);
    }

    private static void mostrarEndereco(Endereco mensagem){
        JOptionPane.showMessageDialog(null,mensagem);
    }

    public static void main(String[] args){
    GerenciaDeHorarios central = new GerenciaDeHorarios();
    boolean keep = true;

        while (keep = true){
            String opt = ler("1.Cadastrar cliente\n"
                    + "2.Remover cliente\n"
                    + "3.Procurar cliente\n"
                    + "4.Procurar telefone\n"
                    + "5.Procurar Email\n"
                    + "6.Procurar endereço\n"
                    + "7.Sair"
                    );
            try {
                switch (opt){
                    case "1":
                        String nome = ler("nome: ");
                        String cpf = ler("CPF: ");
                        if (nome.isEmpty() || cpf.isEmpty()){
                            mostrar("Por favor, digite nome e CPF.");
                            break;
                        }
                        central.cadastrarCliente(new Cliente(nome, cpf, ler("Telefone: "), ler("Email: "), ler("Endereço: ")));
                        mostrar("Cliente cadastrado");
                        break;
                    case "2":
                        central.removerCliente(ler("Nome: "), ler("CPF: "));
                        mostrar("Cliente removido.");
                        break;
                    case "3":
                        mostrar(central.procurarCliente(ler("Nome: "), ler("CPF: ")));
                        break;
                    case "4":
                        mostrar(central.procurarTelefoneCliente(ler("Nome: "), ler("CPF: ")));
                        break;
                    case "5":
                        mostrar(central.procurarEmailCliente(ler("Nome: "), ler("CPF: ")));
                        break;
                    case "6":
                        mostrarEndereco(central.procurarEnderecoCliente(ler("Nome: "), ler("CPF: ")));
                        break;
                    case "7":
                        keep = false;
                        break;
                    case "":
                        keep = false;
                        break;
                    default:
                        keep = false;
                        mostrar("Opção inválida.");
                        break;
                }
            } catch (ClienteJaExisteException | ClienteNaoExisteException e){
                mostrar(e.getMessage());
            }
        }
    }
}  //quando termina o período? =P