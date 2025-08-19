package co.raigosa.biblioteca;

import co.raigosa.biblioteca.principal.MenuConsola;
import co.raigosa.biblioteca.service.BibliotecaService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class BibliotecaApp implements CommandLineRunner {
  private final BibliotecaService svc;

  public BibliotecaApp(BibliotecaService svc){ this.svc = svc; }

  public static void main(String[] args){
    SpringApplication.run(BibliotecaApp.class, args);
  }

  @Override public void run(String... args) {
    new MenuConsola(svc).loop();
  }
}
