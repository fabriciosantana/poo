import java.util.Locale;
import java.util.Scanner;

public class GradeAnalyzer {

    public static double calculateAverage(int[] grades) {
        if (grades == null || grades.length == 0) {
            throw new IllegalArgumentException("O array de notas não pode ser vazio.");
        }

        int soma = 0;
        for (int grade : grades) {
            soma += grade;
        }

        return (double) soma / grades.length;
    }

    public static int findHighestGrade(int[] grades) {
        if (grades == null || grades.length == 0) {
            throw new IllegalArgumentException("O array de notas não pode ser vazio.");
        }

        int maior = grades[0];
        for (int i = 1; i < grades.length; i++) {
            if (grades[i] > maior) {
                maior = grades[i];
            }
        }
        return maior;
    }

    public static int findLowestGrade(int[] grades) {
        if (grades == null || grades.length == 0) {
            throw new IllegalArgumentException("O array de notas não pode ser vazio.");
        }

        int menor = grades[0];
        for (int i = 1; i < grades.length; i++) {
            if (grades[i] < menor) {
                menor = grades[i];
            }
        }
        return menor;
    }

    public static int countGradesAtOrAboveAverage(int[] grades) {
        double media = calculateAverage(grades);
        int contar = 0;

        for (int nota : grades) {
            if (nota >= media) {
                contar++;
            }
        }
        return contar;
    }

    public static int[] calculateFrequency(int[] grades) {
        int[] frequencia = new int[11];
        if (grades == null) {
            return frequencia;
        }

        for (int nota : grades) {
            int bucket = nota / 10;
            if (bucket > 10) {
                bucket = 10;
            }
            frequencia[bucket]++;
        }
        return frequencia;
    }

    public static String formatFrequencyLine(int index, int frequency) {
        if (index == 10) {
            return "100: " + frequency;
        }

        int lowerBound = index * 10;
        int upperBound = lowerBound + 9;
        return String.format("%02d-%02d: %d", lowerBound, upperBound, frequency);
    }

    private static int readPositiveInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNextInt()) {
                scanner.next();
                System.out.println("Entrada inválida. Digite um número inteiro maior que zero.");
                continue;
            }

            int valor = scanner.nextInt();
            if (valor > 0) {
                return valor;
            }

            System.out.println("A quantidade de estudantes deve ser maior que zero.");
        }
    }

    private static int readGradeInRange(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNextInt()) {
                scanner.next();
                System.out.println("Entrada inválida. Digite uma nota inteira entre 0 e 100.");
                continue;
            }

            int nota = scanner.nextInt();
            if (nota >= 0 && nota <= 100) {
                return nota;
            }

            System.out.println("A nota deve estar entre 0 e 100.");
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        int studentCount = readPositiveInt(scanner, "Digite a quantidade de estudantes: ");
        int[] notas = new int[studentCount];

        for (int i = 0; i < studentCount; i++) {
            notas[i] = readGradeInRange(
                scanner,
                "Digite a nota do estudante " + (i + 1) + ": "
            );
        }

        double media = calculateAverage(notas);
        int maior = findHighestGrade(notas);
        int menor = findLowestGrade(notas);
        int acimaOuIgualMedia = countGradesAtOrAboveAverage(notas);
        int[] frequencia = calculateFrequency(notas);

        System.out.println();
        System.out.printf(Locale.US, "Média da turma: %.2f%n", media);
        System.out.println("Maior nota: " + maior);
        System.out.println("Menor nota: " + menor);
        System.out.println("Notas acima ou iguais à média: " + acimaOuIgualMedia);
        System.out.println();
        System.out.println("Distribuição de notas:");

        for (int i = 0; i < frequencia.length; i++) {
            System.out.println(formatFrequencyLine(i, frequencia[i]));
        }
        scanner.close();
    }
}