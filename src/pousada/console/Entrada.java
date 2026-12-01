package pousada.console;

import java.io.InputStream;
import java.nio.charset.Charset;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Scanner;


public class Entrada {

    private static final DateTimeFormatter FORMATO_DATA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);


    public static class FimDaEntrada extends RuntimeException {
        public FimDaEntrada() { super("Entrada encerrada."); }
    }

    private final Scanner scanner;

    public Entrada(InputStream in, Charset charset) {
        this.scanner = new Scanner(in, charset);
    }

    public String linha(String rotulo) {
        System.out.print(rotulo);
        if (!scanner.hasNextLine()) throw new FimDaEntrada();
        return scanner.nextLine().trim();
    }

    public String texto(String rotulo) {
        while (true) {
            String s = linha(rotulo + ": ");
            if (!s.isEmpty()) return s;
            System.out.println("  Campo obrigatório.");
        }
    }

    public String textoOpcional(String rotulo, String atual) {
        String s = linha(rotulo + " [" + atual + "]: ");
        return s.isEmpty() ? atual : s;
    }

    public int inteiro(String rotulo, int min, int max) {
        while (true) {
            String s = linha(rotulo + ": ");
            try {
                int n = Integer.parseInt(s);
                if (n >= min && n <= max) return n;
            } catch (NumberFormatException e) {            
            }
            System.out.printf("  Digite um número inteiro entre %d e %d.%n", min, max);
        }
    }

    public int inteiroOpcional(String rotulo, int atual, int min, int max) {
        while (true) {
            String s = linha(rotulo + " [" + atual + "]: ");
            if (s.isEmpty()) return atual;
            try {
                int n = Integer.parseInt(s);
                if (n >= min && n <= max) return n;
            } catch (NumberFormatException e) {                
            }
            System.out.printf("  Digite um número inteiro entre %d e %d.%n", min, max);
        }
    }

    public long id(String rotulo) {
        return inteiro(rotulo, 1, Integer.MAX_VALUE);
    }

    public double valor(String rotulo) {
        while (true) {
            Double v = converterValor(linha(rotulo + ": "));
            if (v != null) return v;
            System.out.println("  Digite um valor maior que zero (ex.: 250,00).");
        }
    }

    public double valorOpcional(String rotulo, double atual) {
        while (true) {
            String s = linha(String.format("%s [%.2f]: ", rotulo, atual));
            if (s.isEmpty()) return atual;
            Double v = converterValor(s);
            if (v != null) return v;
            System.out.println("  Digite um valor maior que zero (ex.: 250,00).");
        }
    }

    private Double converterValor(String s) {
        try {
            double v = Double.parseDouble(s.replace(",", "."));
            return v > 0 ? v : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }


    public LocalDate data(String rotulo) {
        while (true) {
            String s = linha(rotulo + " (dd/mm/aaaa): ");
            try {
                return LocalDate.parse(s, FORMATO_DATA);
            } catch (DateTimeParseException e) {
                System.out.println("  Data inválida. Use o formato dd/mm/aaaa (ex.: 05/12/2026).");
            }
        }
    }
    
    public boolean simNao(String rotulo) {
        while (true) {
            String s = linha(rotulo + " (s/n): ").toLowerCase();
            if (s.equals("s") || s.equals("sim")) return true;
            if (s.equals("n") || s.equals("nao") || s.equals("não")) return false;
            System.out.println("  Responda s ou n.");
        }
    }
}
