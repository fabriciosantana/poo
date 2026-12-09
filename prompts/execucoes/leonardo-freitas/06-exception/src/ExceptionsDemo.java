import java.util.InputMismatchException;
import java.util.Scanner;

/**
 * Demonstrações do prompt 06 — Tratamento de Exceções.
 * As leituras usam Scanner sobre String para que a execução seja reproduzível.
 *
 * Execução: javac -d out src/*.java && java -cp out ExceptionsDemo
 */
public class ExceptionsDemo {

    public static void main(String[] args) {
        secao("1. Divisão com try/catch (ArithmeticException e InputMismatchException)");
        dividir("10 2");
        dividir("10 0");
        dividir("10 abc");

        secao("2. throw: validarIdade");
        for (int idade : new int[] {25, -3}) {
            try {
                validarIdade(idade);
                System.out.println("Idade " + idade + " válida");
            } catch (IllegalArgumentException e) {
                System.out.println("Erro: " + e.getMessage());
            }
        }

        secao("3. Prevenir em vez de tratar");
        System.out.println("divisaoSegura(8, 0) = " + divisaoSegura(8, 0));

        secao("4. finally fechando o Scanner");
        lerComFinally("42");
        lerComFinally("quarenta");

        secao("5. Encadeamento de exceções");
        try {
            converter("12x");
        } catch (IllegalArgumentException e) {
            System.out.println("Capturada: " + e.getMessage());
            System.out.println("Causa original: " + e.getCause());
            e.printStackTrace(System.out); // mostra "Caused by: java.lang.NumberFormatException"
        }

        secao("6. Exceção personalizada SaldoInsuficienteException");
        Conta conta = new Conta(100.0);
        for (double valor : new double[] {30.0, 500.0}) {
            try {
                conta.sacar(valor);
                System.out.printf("Saque de %.2f realizado. Saldo: %.2f%n", valor, conta.getSaldo());
            } catch (SaldoInsuficienteException e) {
                System.out.println("Operação negada: " + e.getMessage());
            }
        }

        secao("7. try-with-resources");
        try (Scanner sc = new Scanner("Ana 30");
             Recurso recurso = new Recurso("conexão-demo")) {
            System.out.println("Lido: " + sc.next() + ", " + sc.nextInt() + " usando " + recurso.nome());
        }
    }

    static void dividir(String entrada) {
        Scanner sc = new Scanner(entrada);
        try {
            int a = sc.nextInt();
            int b = sc.nextInt();
            System.out.println(a + " / " + b + " = " + (a / b));
        } catch (ArithmeticException e) {
            System.out.println("Não é possível dividir por zero.");
        } catch (InputMismatchException e) {
            System.out.println("Entrada inválida: digite apenas números inteiros.");
        } finally {
            sc.close();
        }
    }

    static void validarIdade(int idade) {
        if (idade < 0) {
            throw new IllegalArgumentException("Idade não pode ser negativa: " + idade);
        }
    }

    static String divisaoSegura(int a, int b) {
        if (b == 0) {
            return "indefinido (divisor zero verificado antes da operação)";
        }
        return String.valueOf(a / b);
    }

    static void lerComFinally(String entrada) {
        Scanner sc = null;
        try {
            sc = new Scanner(entrada);
            System.out.println("Número lido: " + sc.nextInt());
        } catch (InputMismatchException e) {
            System.out.println("Valor não numérico: " + entrada);
        } finally {
            if (sc != null) {
                sc.close();
            }
            System.out.println("finally executado: Scanner fechado");
        }
    }

    static int converter(String texto) {
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Não foi possível converter '" + texto + "' em número", e);
        }
    }

    static void secao(String titulo) {
        System.out.println();
        System.out.println("== " + titulo + " ==");
    }

    /** Checada: o chamador é obrigado a decidir o que fazer com saldo insuficiente. */
    static class SaldoInsuficienteException extends Exception {
        SaldoInsuficienteException(double saldo, double valor) {
            super(String.format("saldo insuficiente (saldo: %.2f, saque solicitado: %.2f)", saldo, valor));
        }
    }

    static class Conta {
        private double saldo;

        Conta(double saldoInicial) {
            this.saldo = saldoInicial;
        }

        void sacar(double valor) throws SaldoInsuficienteException {
            if (valor <= 0) {
                throw new IllegalArgumentException("Valor do saque deve ser positivo");
            }
            if (valor > saldo) {
                throw new SaldoInsuficienteException(saldo, valor);
            }
            saldo -= valor;
        }

        double getSaldo() {
            return saldo;
        }
    }

    record Recurso(String nome) implements AutoCloseable {
        @Override
        public void close() {
            System.out.println("Recurso '" + nome + "' fechado automaticamente");
        }
    }
}
