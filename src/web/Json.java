package web;

import exceptions.RegraNegocioException;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Conversor JSON mínimo (sem bibliotecas externas) usado pela API da
 * interface gráfica. Escreve Map, Collection, String, Number, Boolean e null;
 * lê objetos, listas, textos, números, booleanos e null.
 */
public final class Json {

    private Json() {
    }

    // ---------------- Escrita ----------------

    public static String escrever(Object valor) {
        StringBuilder sb = new StringBuilder();
        escrever(valor, sb);
        return sb.toString();
    }

    private static void escrever(Object valor, StringBuilder sb) {
        if (valor == null) {
            sb.append("null");
        } else if (valor instanceof String s) {
            escreverTexto(s, sb);
        } else if (valor instanceof Number || valor instanceof Boolean) {
            sb.append(valor);
        } else if (valor instanceof Map<?, ?> mapa) {
            sb.append('{');
            boolean primeiro = true;
            for (Map.Entry<?, ?> e : mapa.entrySet()) {
                if (!primeiro) {
                    sb.append(',');
                }
                primeiro = false;
                escreverTexto(String.valueOf(e.getKey()), sb);
                sb.append(':');
                escrever(e.getValue(), sb);
            }
            sb.append('}');
        } else if (valor instanceof Collection<?> lista) {
            sb.append('[');
            boolean primeiro = true;
            for (Object item : lista) {
                if (!primeiro) {
                    sb.append(',');
                }
                primeiro = false;
                escrever(item, sb);
            }
            sb.append(']');
        } else {
            escreverTexto(valor.toString(), sb);
        }
    }

    private static void escreverTexto(String s, StringBuilder sb) {
        sb.append('"');
        for (char c : s.toCharArray()) {
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20 || c == '<' || c == '>') {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        sb.append('"');
    }

    // ---------------- Leitura ----------------

    public static Object ler(String texto) throws RegraNegocioException {
        Leitor leitor = new Leitor(texto == null ? "" : texto);
        leitor.pularEspacos();
        Object valor = leitor.lerValor();
        leitor.pularEspacos();
        if (!leitor.fim()) {
            throw new RegraNegocioException("JSON inválido: conteúdo extra no final.");
        }
        return valor;
    }

    @SuppressWarnings("unchecked")
    public static Map<String, Object> lerObjeto(String texto) throws RegraNegocioException {
        Object valor = ler(texto);
        if (!(valor instanceof Map)) {
            throw new RegraNegocioException("O corpo da requisição deve ser um objeto JSON.");
        }
        return (Map<String, Object>) valor;
    }

    private static final class Leitor {
        private final String s;
        private int pos;

        Leitor(String s) {
            this.s = s;
        }

        boolean fim() {
            return pos >= s.length();
        }

        void pularEspacos() {
            while (!fim() && Character.isWhitespace(s.charAt(pos))) {
                pos++;
            }
        }

        char atual() throws RegraNegocioException {
            if (fim()) {
                throw new RegraNegocioException("JSON inválido: fim inesperado.");
            }
            return s.charAt(pos);
        }

        void esperar(char c) throws RegraNegocioException {
            if (atual() != c) {
                throw new RegraNegocioException("JSON inválido: esperado '" + c + "' na posição " + pos + ".");
            }
            pos++;
        }

        Object lerValor() throws RegraNegocioException {
            pularEspacos();
            char c = atual();
            if (c == '{') {
                return lerMapa();
            }
            if (c == '[') {
                return lerLista();
            }
            if (c == '"') {
                return lerTexto();
            }
            if (s.startsWith("true", pos)) {
                pos += 4;
                return Boolean.TRUE;
            }
            if (s.startsWith("false", pos)) {
                pos += 5;
                return Boolean.FALSE;
            }
            if (s.startsWith("null", pos)) {
                pos += 4;
                return null;
            }
            return lerNumero();
        }

        Map<String, Object> lerMapa() throws RegraNegocioException {
            Map<String, Object> mapa = new LinkedHashMap<>();
            esperar('{');
            pularEspacos();
            if (atual() == '}') {
                pos++;
                return mapa;
            }
            while (true) {
                pularEspacos();
                String chave = lerTexto();
                pularEspacos();
                esperar(':');
                mapa.put(chave, lerValor());
                pularEspacos();
                if (atual() == ',') {
                    pos++;
                } else {
                    esperar('}');
                    return mapa;
                }
            }
        }

        List<Object> lerLista() throws RegraNegocioException {
            List<Object> lista = new ArrayList<>();
            esperar('[');
            pularEspacos();
            if (atual() == ']') {
                pos++;
                return lista;
            }
            while (true) {
                lista.add(lerValor());
                pularEspacos();
                if (atual() == ',') {
                    pos++;
                } else {
                    esperar(']');
                    return lista;
                }
            }
        }

        String lerTexto() throws RegraNegocioException {
            esperar('"');
            StringBuilder sb = new StringBuilder();
            while (true) {
                char c = atual();
                pos++;
                if (c == '"') {
                    return sb.toString();
                }
                if (c == '\\') {
                    char e = atual();
                    pos++;
                    switch (e) {
                        case 'n' -> sb.append('\n');
                        case 't' -> sb.append('\t');
                        case 'r' -> sb.append('\r');
                        case 'b' -> sb.append('\b');
                        case 'f' -> sb.append('\f');
                        case 'u' -> {
                            if (pos + 4 > s.length()) {
                                throw new RegraNegocioException("JSON inválido: escape unicode incompleto.");
                            }
                            try {
                                sb.append((char) Integer.parseInt(s.substring(pos, pos + 4), 16));
                            } catch (NumberFormatException ex) {
                                throw new RegraNegocioException("JSON inválido: escape unicode incorreto.");
                            }
                            pos += 4;
                        }
                        default -> sb.append(e);
                    }
                } else {
                    sb.append(c);
                }
            }
        }

        Number lerNumero() throws RegraNegocioException {
            int inicio = pos;
            while (!fim() && "+-0123456789.eE".indexOf(s.charAt(pos)) >= 0) {
                pos++;
            }
            String numero = s.substring(inicio, pos);
            if (numero.isEmpty()) {
                throw new RegraNegocioException("JSON inválido na posição " + inicio + ".");
            }
            try {
                return Double.parseDouble(numero);
            } catch (NumberFormatException ex) {
                throw new RegraNegocioException("JSON inválido: número \"" + numero + "\".");
            }
        }
    }
}
