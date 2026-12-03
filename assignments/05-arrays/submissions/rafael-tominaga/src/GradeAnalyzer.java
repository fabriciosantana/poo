import java.util.Locale;
import java.util.Scanner;

public class GradeAnalyzer {

    // Soma todas as notas percorrendo o array e divide pela quantidade
    public static double calculateAverage(int[] grades) {
        int sum = 0;
        for (int grade : grades) {
            sum += grade;
        }
        return (double) sum / grades.length;
    }

    // Percorre o array guardando a maior nota encontrada (sem ordenar)
    public static int findHighestGrade(int[] grades) {
        int highest = grades[0];
        for (int grade : grades) {
            if (grade > highest) {
                highest = grade;
            }
        }
        return highest;
    }

    // Percorre o array guardando a menor nota encontrada (sem ordenar)
    public static int findLowestGrade(int[] grades) {
        int lowest = grades[0];
        for (int grade : grades) {
            if (grade < lowest) {
                lowest = grade;
            }
        }
        return lowest;
    }

    // Conta quantas notas são maiores ou iguais à média
    public static int countGradesAtOrAboveAverage(int[] grades) {
        double average = calculateAverage(grades);
        int count = 0;
        for (int grade : grades) {
            if (grade >= average) {
                count++;
            }
        }
        return count;
    }

    // Distribuição em 11 faixas: o índice é a nota dividida por 10 (divisão inteira).
    // Assim, 0-9 vai para o índice 0, ..., 90-99 para o 9 e 100 para o 10.
    public static int[] calculateFrequency(int[] grades) {
        int[] frequency = new int[11];
        for (int grade : grades) {
            frequency[grade / 10]++;
        }
        return frequency;
    }

    // Formata a linha da distribuição: "00-09: 2", "70-79: 3" ou "100: 1"
    public static String formatFrequencyLine(int index, int frequency) {
        if (index == 10) {
            return String.format("%d: %d", 100, frequency);
        }
        return String.format("%02d-%02d: %d", index * 10, index * 10 + 9, frequency);
    }

    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);

        // Quantidade de estudantes: deve ser maior que zero
        int studentCount = readInt(input, "Digite a quantidade de estudantes: ");
        while (studentCount <= 0) {
            System.out.println("A quantidade de estudantes deve ser maior que zero.");
            studentCount = readInt(input, "Digite a quantidade de estudantes: ");
        }

        // Leitura das notas: cada uma deve estar entre 0 e 100
        int[] grades = new int[studentCount];
        for (int i = 0; i < grades.length; i++) {
            String prompt = "Digite a nota do estudante " + (i + 1) + ": ";
            int grade = readInt(input, prompt);
            while (grade < 0 || grade > 100) {
                System.out.println("A nota deve estar entre 0 e 100.");
                grade = readInt(input, prompt);
            }
            grades[i] = grade;
        }

        System.out.println();
        System.out.printf(Locale.US, "Média da turma: %.2f%n", calculateAverage(grades));
        System.out.println("Maior nota: " + findHighestGrade(grades));
        System.out.println("Menor nota: " + findLowestGrade(grades));
        System.out.println("Notas acima ou iguais à média: " + countGradesAtOrAboveAverage(grades));

        System.out.println();
        System.out.println("Distribuição de notas:");
        int[] frequency = calculateFrequency(grades);
        for (int i = 0; i < frequency.length; i++) {
            System.out.println(formatFrequencyLine(i, frequency[i]));
        }

        input.close();
    }

    // Lê um inteiro; se o usuário digitar algo que não é número, pede novamente
    private static int readInt(Scanner input, String prompt) {
        System.out.print(prompt);
        while (!input.hasNextInt()) {
            input.next(); // descarta a entrada inválida
            System.out.println("Entrada inválida. Digite um número inteiro.");
            System.out.print(prompt);
        }
        return input.nextInt();
    }
}
