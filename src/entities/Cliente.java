package entities;

import exceptions.RegraNegocioException;

public class Cliente {
    private final int id;
    private String nome;
    private final String cpf;

    public Cliente(int id, String nome, String cpf) throws RegraNegocioException {
        if (id <= 0) {
            throw new RegraNegocioException("O identificador do cliente deve ser maior que zero.");
        }
        this.id = id;
        setNome(nome);
        this.cpf = normalizarCpf(cpf);
    }

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getCpf() {
        return cpf;
    }

    public void setNome(String nome) throws RegraNegocioException {
        if (nome == null || nome.isBlank()) {
            throw new RegraNegocioException("O nome do cliente não pode ser vazio.");
        }
        this.nome = nome.trim();
    }

    // Remove pontos e traço e confirma que restaram exatamente 11 dígitos.
    public static String normalizarCpf(String cpf) throws RegraNegocioException {
        if (cpf == null || cpf.isBlank()) {
            throw new RegraNegocioException("O CPF não pode ser vazio.");
        }
        String apenasDigitos = cpf.replaceAll("[.\\-\\s]", "");
        if (!apenasDigitos.matches("\\d{11}")) {
            throw new RegraNegocioException("CPF inválido: informe 11 dígitos numéricos.");
        }
        return apenasDigitos;
    }

    @Override
    public String toString() {
        return String.format("[Cliente %d] Nome: %s | CPF: %s", id, nome, cpf);
    }
}
