import java.util.*;
import java.io.*;   // Para manejar archivos

public class VacunacionSets {

    public static void main(String[] args) {
        final int TOTAL_CIUDADANOS = 500;
        final int PFIZER_ANY = 75;
        final int ASTRA_ANY  = 75;
        final double PROB_SEGUNDA_DOSIS = 0.60;

        Random rnd = new Random();

        Set<String> U = construirUniverso(TOTAL_CIUDADANOS);
        Set<String> pfizerAny = seleccionarAleatorios(U, PFIZER_ANY, rnd);
        Set<String> astraAny  = seleccionarAleatorios(U, ASTRA_ANY,  rnd);

        Set<String> P1 = new HashSet<>();
        Set<String> P2 = new HashSet<>();
        Set<String> A1 = new HashSet<>();
        Set<String> A2 = new HashSet<>();

        for (String c : pfizerAny) {
            P1.add(c);
            if (rnd.nextDouble() < PROB_SEGUNDA_DOSIS) {
                P2.add(c);
            }
        }

        for (String c : astraAny) {
            A1.add(c);
            if (rnd.nextDouble() < PROB_SEGUNDA_DOSIS) {
                A2.add(c);
            }
        }

        Set<String> PFIZER = union(P1, P2);
        Set<String> ASTRA = union(A1, A2);
        Set<String> DOSIS1 = union(P1, A1);
        Set<String> DOSIS2 = union(P2, A2);
        Set<String> AMBAS_DOSIS = interseccion(DOSIS1, DOSIS2);

        Set<String> SOLO_PFIZER = diferencia(PFIZER, ASTRA);
        Set<String> SOLO_ASTRA = diferencia(ASTRA, PFIZER);
        Set<String> VACUNADOS = union(PFIZER, ASTRA);
        Set<String> NO_VACUNADOS = diferencia(U, VACUNADOS);

        System.out.println("===== RESUMEN (cantidades) =====");
        System.out.println("Total de ciudadanos: " + U.size());
        System.out.println("Pfizer (≥1 dosis): " + PFIZER.size());
        System.out.println("Astra  (≥1 dosis): " + ASTRA.size());
        System.out.println("Ambas dosis: " + AMBAS_DOSIS.size());
        System.out.println("Solo Pfizer: " + SOLO_PFIZER.size());
        System.out.println("Solo Astra : " + SOLO_ASTRA.size());
        System.out.println("No vacunados: " + NO_VACUNADOS.size());
        System.out.println();

        // Imprimir en consola y guardar a archivo
        exportar("No_Vacunados.txt", "1) No vacunados", NO_VACUNADOS);
        exportar("Ambas_Dosis.txt", "2) Han recibido ambas dosis", AMBAS_DOSIS);
        exportar("Solo_Pfizer.txt", "3) Solo han recibido Pfizer", SOLO_PFIZER);
        exportar("Solo_Astra.txt", "4) Solo han recibido AstraZeneca", SOLO_ASTRA);
    }

    private static Set<String> construirUniverso(int n) {
        Set<String> U = new HashSet<>();
        for (int i = 1; i <= n; i++) {
            U.add("Ciudadano " + i);
        }
        return U;
    }

    private static Set<String> seleccionarAleatorios(Set<String> universo, int k, Random rnd) {
        List<String> lista = new ArrayList<>(universo);
        Collections.shuffle(lista, rnd);
        return new HashSet<>(lista.subList(0, k));
    }

    private static Set<String> union(Set<String> A, Set<String> B) {
        Set<String> R = new HashSet<>(A);
        R.addAll(B);
        return R;
    }

    private static Set<String> interseccion(Set<String> A, Set<String> B) {
        Set<String> R = new HashSet<>(A);
        R.retainAll(B);
        return R;
    }

    private static Set<String> diferencia(Set<String> A, Set<String> B) {
        Set<String> R = new HashSet<>(A);
        R.removeAll(B);
        return R;
    }

    // 🔹 Exportar a archivo .txt
    private static void exportar(String nombreArchivo, String titulo, Set<String> S) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(nombreArchivo))) {
            List<String> lista = new ArrayList<>(S);
            Collections.sort(lista, Comparator.comparingInt(VacunacionSets::numeroCiudadano));

            pw.println("=== " + titulo + " (" + S.size() + ") ===");
            for (String c : lista) {
                pw.println(c);
            }

            System.out.println("Archivo generado: " + nombreArchivo);
        } catch (IOException e) {
            System.out.println("Error al escribir en archivo: " + nombreArchivo);
            e.printStackTrace();
        }
    }

    private static int numeroCiudadano(String nombre) {
        String[] partes = nombre.split(" ");
        return Integer.parseInt(partes[1]);
    }
}
