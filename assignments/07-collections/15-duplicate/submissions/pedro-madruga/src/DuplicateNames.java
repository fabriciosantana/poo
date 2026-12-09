import java.util.Scanner;
import java.util.Set;
import java.util.TreeSet;

public class DuplicateNames {

    private static final String END_INPUT = "fim";
    private static final String END_SEARCH = "sair";

    private static Set<String> createNameSet() {
        return new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Set<String> names = createNameSet();

        System.out.println("Digite os nomes (digite 'fim' para encerrar):");
        while (true) {
            System.out.print("> ");
            String input = scanner.nextLine().trim();
            if (input.equalsIgnoreCase(END_INPUT)) {
                break;
            }
            if (input.isEmpty()) {
                continue;
            }
            if (!names.add(input)) {
                System.out.println("Nome já cadastrado, ignorado.");
            }
        }

        System.out.println();
        System.out.println("Nomes cadastrados:");
        System.out.println(names);

        System.out.println();
        System.out.println("Pesquisar nomes (digite 'sair' para encerrar):");
        while (true) {
            System.out.print("> ");
            String search = scanner.nextLine().trim();
            if (search.equalsIgnoreCase(END_SEARCH)) {
                break;
            }
            if (names.contains(search)) {
                System.out.println("Nome encontrado.");
            } else {
                System.out.println("Nome não encontrado.");
            }
        }

        scanner.close();
    }
}
