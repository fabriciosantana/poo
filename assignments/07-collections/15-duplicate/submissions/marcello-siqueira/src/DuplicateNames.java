import java.util.Scanner;
import java.util.Set;
import java.util.TreeSet;

public class DuplicateNames {

    public static void main(String[] args) {
        // TreeSet com comparador case-insensitive: "ana" e "Ana" são o mesmo nome,
        // fica a grafia da primeira vez que foi digitado e a lista sai em ordem alfabética
        Set<String> names = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        Scanner scanner = new Scanner(System.in);

        System.out.println("Digite os nomes (digite 'fim' para encerrar):");
        System.out.print("> ");
        while (scanner.hasNextLine()) {
            String name = scanner.nextLine().trim();
            if (name.equalsIgnoreCase("fim")) {
                break;
            }
            if (!name.isEmpty()) {
                names.add(name);
            }
            System.out.print("> ");
        }

        System.out.println();
        System.out.println("Nomes cadastrados:");
        System.out.println(names);

        System.out.println();
        System.out.println("Pesquisar nomes (digite 'sair' para encerrar):");
        System.out.print("> ");
        while (scanner.hasNextLine()) {
            String name = scanner.nextLine().trim();
            if (name.equalsIgnoreCase("sair")) {
                break;
            }
            System.out.println(names.contains(name) ? "Nome encontrado." : "Nome não encontrado.");
            System.out.print("> ");
        }

        scanner.close();
    }
}
