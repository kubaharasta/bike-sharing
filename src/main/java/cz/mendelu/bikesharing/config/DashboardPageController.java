package cz.mendelu.bikesharing.config;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;

@Controller
public class DashboardPageController {

    @GetMapping({"/", "/dashboard"})
    public String dashboard(Model model) {
        LocalDate to = LocalDate.now();
        LocalDate from = to.minusDays(30);

        model.addAttribute("pageTitle", "Bike Sharing Dashboard");
        model.addAttribute("apiEndpoint", "/statistics/dashboard");
        model.addAttribute("defaultFrom", from);
        model.addAttribute("defaultTo", to);

        return "dashboard";
    }
}
