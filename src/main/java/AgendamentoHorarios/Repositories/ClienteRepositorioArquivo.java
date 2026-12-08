package AgendamentoHorarios.Repositories;

import AgendamentoHorarios.Exceptions.RepositorioException;
import AgendamentoHorarios.Models.Cliente;
import AgendamentoHorarios.Models.Endereco;
import AgendamentoHorarios.Models.Telefone;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class ClienteRepositorioArquivo implements ClienteRepositorio {

    private static final String ARQUIVO_PADRAO = "clientes.txt";
    private static final String SEPARADOR_CAMPO = ";";
    private static final String SEPARADOR_TELEFONE = ",";

    private static final int TOTAL_CAMPOS = 5;
    private static final int CAMPO_NOME = 0;
    private static final int CAMPO_CPF = 1;
    private static final int CAMPO_TELEFONES = 2;
    private static final int CAMPO_EMAIL = 3;
    private static final int CAMPO_ENDERECO = 4;

    private final Path arquivo;
    private final List<Cliente> clientes = new ArrayList<>();

    public ClienteRepositorioArquivo() {
        this(Path.of(ARQUIVO_PADRAO));
    }

    public ClienteRepositorioArquivo(Path arquivo) {
        this.arquivo = arquivo;
        carregar();
    }

    @Override
    public List<Cliente> listarTodos() {
        return Collections.unmodifiableList(clientes);
    }

    @Override
    public Optional<Cliente> buscarPorCpf(String cpf) {
        String cpfNormalizado = Cliente.normalizarCpf(cpf);
        for (Cliente c : clientes) {
            if (c.getCPF().equals(cpfNormalizado)) {
                return Optional.of(c);
            }
        }
        return Optional.empty();
    }

    @Override
    public void adicionar(Cliente cliente) {
        clientes.add(cliente);
        salvar();
    }

    @Override
    public boolean remover(Cliente cliente) {
        boolean removeu = clientes.remove(cliente);
        if (removeu) {
            salvar();
        }
        return removeu;
    }

    private void carregar() {
        if (!Files.exists(arquivo)) {
            return;
        }
        try {
            for (String linha : Files.readAllLines(arquivo, StandardCharsets.UTF_8)) {
                Optional<Cliente> c = converter(linha);
                if (c.isPresent()) {
                    clientes.add(c.get());
                }
            }
        } catch (IOException e) {
            throw new RepositorioException("Erro ao ler o arquivo de clientes.", e);
        }
    }

    private void salvar() {
        List<String> linhas = new ArrayList<>();
        for (Cliente c : clientes) {
            linhas.add(serializar(c));
        }
        try {
            Files.write(arquivo, linhas, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RepositorioException("Erro ao gravar o arquivo de clientes.", e);
        }
    }

    private Optional<Cliente> converter(String linha) {
        String[] p = linha.split(SEPARADOR_CAMPO, -1);
        if (p.length != TOTAL_CAMPOS) {
            return Optional.empty();
        }
        Endereco endereco = Endereco.fromArquivo(p[CAMPO_ENDERECO]);
        return Optional.of(new Cliente(p[CAMPO_NOME], p[CAMPO_CPF],
                lerTelefones(p[CAMPO_TELEFONES]), endereco, p[CAMPO_EMAIL]));
    }

    private List<Telefone> lerTelefones(String campo) {
        List<Telefone> telefones = new ArrayList<>();
        for (String numero : campo.split(SEPARADOR_TELEFONE)) {
            if (!numero.isBlank()) {
                telefones.add(new Telefone(numero.trim()));
            }
        }
        return telefones;
    }

    private String serializar(Cliente c) {
        List<String> numeros = new ArrayList<>();
        for (Telefone t : c.getTelefones()) {
            numeros.add(t.getNumero().replaceAll("[;|,]", " ").trim());
        }
        return String.join(SEPARADOR_CAMPO,
                limpar(c.getNome()),
                c.getCPF(),
                String.join(SEPARADOR_TELEFONE, numeros),
                limpar(c.getEmail()),
                c.getEndereco().toArquivo());
    }

    private static String limpar(String s) {
        return s == null ? "" : s.replace(SEPARADOR_CAMPO, " ").trim();
    }
}