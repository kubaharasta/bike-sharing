package cz.mendelu.bikesharing.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.ui.ConcurrentModel;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

public class DashboardPageControllerUnitTest {

    private DashboardPageController controller;

    @BeforeEach
    public void setup() {
        controller = new DashboardPageController();
        ReflectionTestUtils.setField(
                controller,
                "keycloakIssuerUri",
                "http://localhost:8080/realms/bike-sharing"
        );
        ReflectionTestUtils.setField(controller, "keycloakClientId", "bike-client");
    }

    @Test
    public void testLogin_AddsKeycloakConfigAndReturnsLoginView() {
        // given
        ConcurrentModel model = new ConcurrentModel();

        // when
        String view = controller.login(model);

        // then
        assertThat(view, equalTo("login"));
        assertThat(model.getAttribute("keycloakUrl"), equalTo("http://localhost:8080"));
        assertThat(model.getAttribute("keycloakRealm"), equalTo("bike-sharing"));
        assertThat(model.getAttribute("keycloakClient"), equalTo("bike-client"));
    }

    @Test
    public void testDashboard_AddsDashboardAttributesAndReturnsDashboardView() {
        // given
        ConcurrentModel model = new ConcurrentModel();

        // when
        String view = controller.dashboard(model);

        // then
        assertThat(view, equalTo("dashboard"));
        assertThat(model.getAttribute("pageTitle"), equalTo("Bike Sharing Dashboard"));
        assertThat(model.getAttribute("apiEndpoint"), equalTo("/statistics/dashboard"));
        assertThat(model.getAttribute("defaultFrom"), notNullValue());
        assertThat(model.getAttribute("defaultTo"), notNullValue());
    }
}
