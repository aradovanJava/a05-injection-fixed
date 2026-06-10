package hr.span.injection.web;

import hr.span.injection.repository.AccountRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * ISPRAVLJENI kontroler. Svaki tip injectiona rijesen na izvoru.
 */
@Controller
public class InjectionController {

    private final AccountRepository repository;
    private final List<String> comments = new ArrayList<>();

    public InjectionController(AccountRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/")
    public String home() {
        return "index";
    }

    // CLIENT-SIDE #1: Reflected XSS -> ISPRAVAK: prikaz kroz th:text (Thymeleaf escapa po defaultu).
    // U templateu vise ne koristimo th:utext. Nikakva promjena u kontroleru nije nuzna.
    @GetMapping("/xss/reflected")
    public String reflectedXss(@RequestParam(defaultValue = "") String q, Model model) {
        model.addAttribute("q", q);
        return "xss-reflected";
    }

    // CLIENT-SIDE #2: Stored XSS -> ISPRAVAK: pohrana ostaje, ali prikaz kroz th:text (escaping).
    @GetMapping("/xss/stored")
    public String storedXss(@RequestParam(required = false) String comment, Model model) {
        if (comment != null && !comment.isBlank()) {
            comments.add(comment);
        }
        model.addAttribute("comments", comments);
        return "xss-stored";
    }

    // SERVER-SIDE #1: SQL Injection -> ISPRAVAK: parametrizirani upit.
    @GetMapping("/sql/search")
    public String sqlSearch(@RequestParam(defaultValue = "C001") String custId, Model model) {
        model.addAttribute("custId", custId);
        model.addAttribute("results", repository.findByCustomerIdSafe(custId));
        return "sql-search";
    }

    // SERVER-SIDE #2: OS Command Injection -> ISPRAVAK:
    //  - NE koristimo shell (nema "sh -c"), nego argumente predajemo izravno procesu;
    //  - dodatno validiramo host allow-listom (samo dopusteni znakovi).
    private static final Pattern HOST_PATTERN = Pattern.compile("^[a-zA-Z0-9.-]{1,253}$");

    @GetMapping("/cmd/ping")
    public String cmdPing(@RequestParam(defaultValue = "localhost") String host, Model model) {
        model.addAttribute("host", host);
        StringBuilder out = new StringBuilder();

        if (!HOST_PATTERN.matcher(host).matches()) {
            out.append("Odbijeno: nedopusten naziv hosta.");
            model.addAttribute("output", out.toString());
            return "cmd-ping";
        }
        try {
            // SIGURNO: bez shella; svaki argument je zaseban element -> ; && | nemaju znacenje
            Process p = new ProcessBuilder("ping", "-c", "1", host)
                    .redirectErrorStream(true).start();
            try (BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream()))) {
                String line;
                while ((line = r.readLine()) != null) {
                    out.append(line).append("\n");
                }
            }
            p.waitFor();
        } catch (Exception e) {
            out.append("Greska kod izvrsavanja.");
        }
        model.addAttribute("output", out.toString());
        return "cmd-ping";
    }

    // SERVER-SIDE #3: SpEL Injection -> ISPRAVAK: NE evaluiramo korisnicki unos.
    //  Umjesto evaluacije proizvoljnog izraza, radimo siguran, ogranicen izracun
    //  (zbroj dva cijela broja) bez ikakvog interpretera.
    @GetMapping("/spel/calc")
    public String spelCalc(@RequestParam(defaultValue = "1") String a,
                           @RequestParam(defaultValue = "1") String b, Model model) {
        model.addAttribute("a", a);
        model.addAttribute("b", b);
        String result;
        try {
            long sum = Long.parseLong(a.trim()) + Long.parseLong(b.trim());
            result = String.valueOf(sum);
        } catch (NumberFormatException e) {
            result = "Unesi dva cijela broja.";
        }
        model.addAttribute("result", result);
        return "spel-calc";
    }
}
