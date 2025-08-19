package co.raigosa.biblioteca.principal;

import co.raigosa.biblioteca.domain.Book;
import co.raigosa.biblioteca.service.BibliotecaService;
import co.raigosa.biblioteca.util.TerminalStyle;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Scanner;

public class MenuConsola {
  private final BibliotecaService svc;
  private final Scanner sc = new Scanner(System.in);

  public MenuConsola(BibliotecaService svc){ this.svc = svc; }

  public void loop(){
    while(true){
      System.out.println(TerminalStyle.CYAN + TerminalStyle.BOLD + "=== Catálogo de Libros (Gutendex) ===" + TerminalStyle.RESET);
      System.out.println("1) Buscar libros (1 página)");
      System.out.println("2) Importar resultados en múltiples páginas");
      System.out.println("3) Agregar libro por ID de Gutendex");
      System.out.println("4) Listar libros guardados");
      System.out.println("5) Listar autores guardados");
      System.out.println("6) Autores vivos en un año");
      System.out.println("7) Libros por idioma (ISO 639-1)");
      System.out.println("8) Top N por descargas");
      System.out.println("9) Exportar libros guardados a JSON/CSV");
      System.out.println("0) Salir");
      System.out.print("Opción: ");
      String in = sc.nextLine().trim();
      int op;
      try { op = Integer.parseInt(in); } catch (Exception e){ System.out.println(TerminalStyle.RED+"Inválido."+TerminalStyle.RESET); continue; }

      try {
        switch (op){
          case 1 -> buscarUnaPagina();
          case 2 -> importarMultiplesPaginas();
          case 3 -> agregarPorId();
          case 4 -> listarLibros();
          case 5 -> listarAutores();
          case 6 -> autoresVivos();
          case 7 -> librosPorIdioma();
          case 8 -> topDescargas();
          case 9 -> exportar();
          case 0 -> { System.out.println("¡Hasta luego!"); return; }
          default -> System.out.println(TerminalStyle.RED+"Opción inválida."+TerminalStyle.RESET);
        }
      } catch (Exception ex){
        System.out.println(TerminalStyle.RED + "Error: " + ex.getMessage() + TerminalStyle.RESET);
      }
      System.out.println();
    }
  }

  private void buscarUnaPagina(){
    System.out.print("Texto a buscar: ");
    String q = sc.nextLine();
    var res = svc.buscar(q);
    if(res.isEmpty()) System.out.println(TerminalStyle.YELLOW+"Sin resultados."+TerminalStyle.RESET);
    else res.forEach(b -> System.out.printf("#%d  %s  (%s)  ↓%d%n",
      b.id(), b.title(),
      b.languages()==null? "" : String.join(",", b.languages()),
      b.download_count()==null?0:b.download_count()));
    System.out.println("Usa la opción 2 para importar varias páginas.");
  }

  private void importarMultiplesPaginas(){
    System.out.print("Texto a buscar: ");
    String q = sc.nextLine();
    System.out.print("¿Cuántas páginas (1-10)? ");
    int p = parseRange(1,10);
    int n = svc.importarMultiplesPaginas(q, p);
    System.out.println(TerminalStyle.GREEN + "Importados: " + n + TerminalStyle.RESET);
  }

  private void agregarPorId(){
    System.out.print("ID de Gutendex: ");
    int id = parseInt();
    var b = svc.agregarPorGutendexId(id);
    System.out.println(TerminalStyle.GREEN + "Guardado: " + b.getTitle() + TerminalStyle.RESET);
  }

  private void listarLibros(){
    var lst = svc.libros();
    if (lst.isEmpty()) { System.out.println(TerminalStyle.YELLOW+"No hay libros."+TerminalStyle.RESET); return; }
    lst.forEach(b -> System.out.printf("[%d] %s | autores: %s | langs: %s | ↓%d%n",
      b.getGutendexId(), b.getTitle(), b.authorsAsString(), b.languagesAsString(),
      b.getDownloadCount()==null?0:b.getDownloadCount()));
  }

  private void listarAutores(){
    var lst = svc.autores();
    if (lst.isEmpty()) { System.out.println(TerminalStyle.YELLOW+"No hay autores."+TerminalStyle.RESET); return; }
    lst.forEach(a -> System.out.printf("%s (%s–%s)%n",
      a.getName(),
      a.getBirthYear()==null? "?" : a.getBirthYear().toString(),
      a.getDeathYear()==null? "?" : a.getDeathYear().toString()));
  }

  private void autoresVivos(){
    System.out.print("Año (YYYY): ");
    int year = parseInt();
    var lst = svc.autoresVivos(year);
    if (lst.isEmpty()) System.out.println(TerminalStyle.YELLOW+"Sin autores vivos para ese año."+TerminalStyle.RESET);
    else lst.forEach(a -> System.out.printf("%s (vivo en %d)%n", a.getName(), year));
  }

  private void librosPorIdioma(){
    System.out.print("Idioma (en/es/fr/...): ");
    String lang = sc.nextLine().trim();
    var lst = svc.librosPorIdioma(lang);
    if (lst.isEmpty()) System.out.println(TerminalStyle.YELLOW+"No hay libros para ese idioma."+TerminalStyle.RESET);
    else lst.forEach(b -> System.out.println(b.getTitle()));
  }

  private void topDescargas(){
    System.out.print("N: ");
    int n = parseInt();
    var lst = svc.topDescargas(n);
    if (lst.isEmpty()) System.out.println(TerminalStyle.YELLOW+"No hay libros."+TerminalStyle.RESET);
    else lst.forEach(b -> System.out.printf("↓%d  %s%n",
      b.getDownloadCount()==null?0:b.getDownloadCount(),
      b.getTitle()));
  }

  private void exportar() throws IOException {
    var lst = svc.libros();
    if (lst.isEmpty()) { System.out.println(TerminalStyle.YELLOW+"No hay libros para exportar."+TerminalStyle.RESET); return; }
    File dir = new File("export"); dir.mkdirs();
    File json = svc.exportarLibrosJSON(lst, new File(dir, "books.json").getPath());
    File csv = svc.exportarLibrosCSV(lst, new File(dir, "books.csv").getPath());
    System.out.println(TerminalStyle.GREEN + "Exportado: " + json.getPath() + " y " + csv.getPath() + TerminalStyle.RESET);
  }

  private int parseInt(){
    try { return Integer.parseInt(sc.nextLine().trim()); }
    catch (Exception e){ System.out.println(TerminalStyle.RED+"Número inválido."+TerminalStyle.RESET); return parseInt(); }
  }
  private int parseRange(int min, int max){
    int v = parseInt();
    if (v<min || v>max){ System.out.println(TerminalStyle.RED+"Fuera de rango."+TerminalStyle.RESET); return parseRange(min,max); }
    return v;
  }
}
