package com.example.customerapi;

import com.example.customerapi.model.*;
import com.example.customerapi.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class VehicleServiceFlowTests {

    @Autowired MockMvc mvc;
    @Autowired UserRepository userRepo;
    @Autowired CustomerRepository customerRepo;
    @Autowired VehicleRepository vehicleRepo;
    @Autowired ServiceItemRepository itemRepo;
    @Autowired ServiceRecordRepository recordRepo;
    @Autowired ServiceRecordItemRepository recordItemRepo;

    @BeforeEach
    void clean() {
        recordItemRepo.deleteAll();
        recordRepo.deleteAll();
        vehicleRepo.deleteAll();
        customerRepo.deleteAll();
        itemRepo.deleteAll();
        userRepo.deleteAll();
    }

    // ---------- Pages and login ----------

    @Test
    void publicPagesOpenWithoutLogin() throws Exception {
        mvc.perform(get("/index")).andExpect(status().isOk());
        mvc.perform(get("/login")).andExpect(status().isOk());
        mvc.perform(get("/register")).andExpect(status().isOk());
        mvc.perform(get("/css/style.css")).andExpect(status().isOk());
    }

    @Test
    void protectedPagesRedirectToLoginPage() throws Exception {
        mvc.perform(get("/admin/dashboard").accept(MediaType.TEXT_HTML))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    void registerThenLoginGoesToRightDashboard() throws Exception {
        register("boss", "secret1", "ADMIN").andExpect(redirectedUrl("/login"));
        register("tech", "secret1", "ADVISOR").andExpect(redirectedUrl("/login"));

        mvc.perform(post("/login").with(csrf()).param("username", "boss").param("password", "secret1").param("role", "admin"))
                .andExpect(redirectedUrl("/admin/dashboard"));
        mvc.perform(post("/login").with(csrf()).param("username", "tech").param("password", "secret1").param("role", "advisor"))
                .andExpect(redirectedUrl("/advisor/dashboard"));
    }

    @Test
    void wrongPasswordAndWrongRoleAreRejected() throws Exception {
        register("boss", "secret1", "ADMIN");
        mvc.perform(post("/login").with(csrf()).param("username", "boss").param("password", "nope123").param("role", "admin"))
                .andExpect(redirectedUrl("/login?error"));
        mvc.perform(post("/login").with(csrf()).param("username", "boss").param("password", "secret1").param("role", "advisor"))
                .andExpect(redirectedUrl("/login?roleMismatch"));
    }

    @Test
    void onlyFirstAdminCanSelfRegister() throws Exception {
        register("boss", "secret1", "ADMIN").andExpect(redirectedUrl("/login"));
        register("hacker", "secret1", "ADMIN").andExpect(status().isOk()); // form shown again with error
        assertThat(userRepo.findByUsername("hacker")).isNull();
    }

    @Test
    void duplicateUsernameIsRejected() throws Exception {
        register("tech", "secret1", "ADVISOR");
        register("tech", "secret2", "ADVISOR").andExpect(status().isOk());
        assertThat(userRepo.count()).isEqualTo(1);
    }

    @Test
    void apiUserCreateNeedsAdmin() throws Exception {
        mvc.perform(post("/api/users/create").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"x\",\"password\":\"secret1\",\"role\":\"ADMIN\"}"))
                .andExpect(status().isUnauthorized());
        assertThat(userRepo.count()).isZero();
    }

    @Test
    void formsWithoutCsrfTokenAreBlocked() throws Exception {
        mvc.perform(post("/register").param("username", "boss").param("password", "secret1").param("role", "ADMIN"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADVISOR")
    void advisorCannotOpenAdminPages() throws Exception {
        mvc.perform(get("/admin/dashboard")).andExpect(status().isForbidden());
    }

    // ---------- Customers and vehicles ----------

    @Test
    @WithMockUser(roles = "ADMIN")
    void addCustomerThenVehicleThenUpdateVehicle() throws Exception {
        mvc.perform(post("/customer/add").with(csrf()).param("name", "Asha").param("email", "asha@example.com"))
                .andExpect(redirectedUrl("/view_details"));
        Customer c = customerRepo.findAll().get(0);

        mvc.perform(post("/customer/addvehicle").with(csrf())
                        .param("customerId", String.valueOf(c.getId()))
                        .param("make", "Honda").param("model", "City").param("registrationNumber", "KA01AB1234"))
                .andExpect(redirectedUrl("/customer/vehicles?id=" + c.getId()));
        Vehicle v = vehicleRepo.findAll().get(0);
        assertThat(v.getCustomer().getId()).isEqualTo(c.getId());

        mvc.perform(post("/customer/updatevehicle").with(csrf())
                        .param("id", String.valueOf(v.getId()))
                        .param("make", "Honda").param("model", "Amaze").param("registrationNumber", "KA01AB1234"))
                .andExpect(redirectedUrl("/customer/vehicles?id=" + c.getId()));
        Vehicle updated = vehicleRepo.findById(v.getId()).orElseThrow();
        assertThat(updated.getModel()).isEqualTo("Amaze");
        assertThat(updated.getCustomer()).isNotNull(); // owner kept

        mvc.perform(get("/customer/vehicles").param("id", String.valueOf(c.getId())))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Amaze")));
        mvc.perform(get("/view_details")).andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void addVehicleForUnknownCustomerShowsError() throws Exception {
        mvc.perform(post("/customer/addvehicle").with(csrf()).param("customerId", "999")
                        .param("make", "A").param("model", "B").param("registrationNumber", "C"))
                .andExpect(redirectedUrl("/view_details"))
                .andExpect(flash().attribute("error", "Customer not found. Check the Customer ID."));
    }

    // ---------- Full service flow ----------

    @Test
    void fullServiceFlowFromScheduleToDispatch() throws Exception {
        Vehicle v = makeVehicle();
        ServiceItem oil = makeItem("Oil change", 500);
        ServiceItem filter = makeItem("Air filter", 250);

        // Before any booking the schedule page offers to schedule it
        mvc.perform(get("/admin/schedule").with(admin()))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Not scheduled")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Schedule Service")));

        // Admin schedules
        mvc.perform(post("/admin/schedule").with(csrf()).with(admin())
                        .param("vehicleId", String.valueOf(v.getId()))
                        .param("serviceDate", "2026-12-01").param("status", "Scheduled"))
                .andExpect(redirectedUrl("/admin/schedule"));
        ServiceRecord r = recordRepo.findAll().get(0);
        assertThat(r.getVehicle().getId()).isEqualTo(v.getId());
        mvc.perform(get("/admin/schedule").with(admin()))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Scheduled for 01 Dec 2026")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Already scheduled")));

        // Admin edits the date: vehicle must stay linked
        mvc.perform(post("/admin/updaterecord").with(csrf()).with(admin())
                        .param("id", String.valueOf(r.getId()))
                        .param("serviceDate", "2026-12-05").param("status", "In Progress"))
                .andExpect(flash().attribute("success", "Service record updated successfully!"));
        r = recordRepo.findById(r.getId()).orElseThrow();
        assertThat(r.getVehicle()).isNotNull();
        assertThat(r.getServiceDate()).isEqualTo(LocalDate.of(2026, 12, 5));

        // "In Progress" records still show for the advisor
        mvc.perform(get("/advisor/dashboard").with(advisor()))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Honda City")));

        // Advisor completes with items
        mvc.perform(post("/advisor/complete").with(csrf()).with(advisor())
                        .param("recordId", String.valueOf(r.getId()))
                        .param("itemIds", String.valueOf(oil.getId()), String.valueOf(filter.getId()))
                        .param("qty__" + oil.getId(), "2").param("qty__" + filter.getId(), "1"))
                .andExpect(flash().attribute("success", "Service completed!"));

        // The finished job moves from My Jobs to the Invoices page
        mvc.perform(get("/advisor/dashboard").with(advisor()))
                .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("KA01AB1234"))));
        mvc.perform(get("/advisor/invoices").with(advisor()))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("KA01AB1234")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString(String.format("INV-%06d", r.getId()))));

        // Once the advisor is done, the schedule page says so
        mvc.perform(get("/admin/schedule").with(admin()))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Service completed")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Schedule Again")))
                .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("Already scheduled"))));

        // Completing again must not add items twice
        mvc.perform(post("/advisor/complete").with(csrf()).with(advisor())
                        .param("recordId", String.valueOf(r.getId()))
                        .param("itemIds", String.valueOf(oil.getId())))
                .andExpect(flash().attribute("error", "This service is already completed."));
        assertThat(recordItemRepo.count()).isEqualTo(2);

        // Both invoices work and show the right total (2*500 + 250 = 1250)
        byte[] pdf = mvc.perform(get("/advisor/invoice/" + r.getId()).with(advisor()))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andExpect(header().string("Content-Disposition",
                        org.hamcrest.Matchers.containsString(String.format("INV-%06d.pdf", r.getId()))))
                .andReturn().getResponse().getContentAsByteArray();
        try (org.apache.pdfbox.pdmodel.PDDocument doc = org.apache.pdfbox.pdmodel.PDDocument.load(pdf)) {
            String text = new org.apache.pdfbox.text.PDFTextStripper().getText(doc);
            assertThat(text).contains("INVOICE", "Honda City", "INR 1,250.00");
        }
        mvc.perform(get("/admin/invoice/" + r.getId()).with(admin()))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF));

        // Can't dispatch before payment
        mvc.perform(post("/admin/dispatch/" + r.getId()).with(csrf()).with(admin()))
                .andExpect(flash().attribute("error", "A vehicle can only be dispatched after payment."));

        // Pay, then the record is still listed and can be dispatched
        mvc.perform(post("/admin/payment/" + r.getId()).with(csrf()).with(admin()))
                .andExpect(flash().attribute("success", "Payment processed!"));
        mvc.perform(get("/admin/completed").with(admin()))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Dispatch")));
        mvc.perform(post("/admin/dispatch/" + r.getId()).with(csrf()).with(admin()))
                .andExpect(flash().attribute("success", "Vehicle dispatched!"));
        assertThat(recordRepo.findById(r.getId()).orElseThrow().getStatus()).isEqualTo("Dispatched");
    }

    @Test
    void completingWithNoItemsShowsMessageNotError() throws Exception {
        ServiceRecord r = makeRecord();
        mvc.perform(post("/advisor/complete").with(csrf()).with(advisor()).param("recordId", String.valueOf(r.getId())))
                .andExpect(redirectedUrl("/advisor/additems/" + r.getId()))
                .andExpect(flash().attribute("error", "Please select at least one item."));
    }

    @Test
    void missingIdsShowMessagesInsteadOfCrashing() throws Exception {
        mvc.perform(get("/admin/updaterecord/999").with(admin())).andExpect(redirectedUrl("/admin/updaterecord"));
        mvc.perform(get("/admin/schedule/999").with(admin())).andExpect(redirectedUrl("/admin/schedule"));
        mvc.perform(get("/admin/invoice/999").with(admin())).andExpect(redirectedUrl("/admin/completed"));
        mvc.perform(post("/admin/payment/999").with(csrf()).with(admin())).andExpect(redirectedUrl("/admin/completed"));
        mvc.perform(get("/advisor/invoice/999").with(advisor())).andExpect(redirectedUrl("/advisor/invoices"));
        mvc.perform(get("/advisor/additems/999").with(advisor())).andExpect(redirectedUrl("/advisor/dashboard"));
    }

    @Test
    void adminPagesRenderWithData() throws Exception {
        makeRecord();
        for (String url : new String[]{"/admin/dashboard", "/admin/servicerecord", "/admin/schedule",
                "/admin/updaterecord", "/admin/completed", "/admin/items"}) {
            mvc.perform(get(url).with(admin())).andExpect(status().isOk());
        }
        mvc.perform(get("/advisor/dashboard").with(advisor())).andExpect(status().isOk());
        mvc.perform(get("/advisor/invoices").with(advisor())).andExpect(status().isOk());
    }

    @Test
    void apiVehicleUpdateKeepsOwner() throws Exception {
        Vehicle v = makeVehicle();
        mvc.perform(put("/api/vehicles/" + v.getId()).with(admin()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"model\":\"Jazz\"}"))
                .andExpect(status().isOk());
        Vehicle updated = vehicleRepo.findById(v.getId()).orElseThrow();
        assertThat(updated.getModel()).isEqualTo("Jazz");
        assertThat(updated.getCustomer()).isNotNull();
    }

    @Test
    void apiRecordsReturnJson() throws Exception {
        makeRecord();
        mvc.perform(get("/api/records").with(admin())).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].vehicle.make").value("Honda"));
    }

    // ---------- helpers ----------

    private org.springframework.test.web.servlet.ResultActions register(String user, String pass, String role) throws Exception {
        return mvc.perform(post("/register").with(csrf())
                .param("username", user).param("email", user + "@example.com")
                .param("password", pass).param("role", role));
    }

    private static org.springframework.test.web.servlet.request.RequestPostProcessor admin() {
        return org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("boss").roles("ADMIN");
    }

    private static org.springframework.test.web.servlet.request.RequestPostProcessor advisor() {
        return org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("tech").roles("ADVISOR");
    }

    private Vehicle makeVehicle() {
        Customer c = new Customer();
        c.setName("Asha");
        c.setEmail("asha@example.com");
        customerRepo.save(c);
        Vehicle v = new Vehicle();
        v.setMake("Honda");
        v.setModel("City");
        v.setRegistrationNumber("KA01AB1234");
        v.setCustomer(c);
        return vehicleRepo.save(v);
    }

    private ServiceItem makeItem(String name, double price) {
        ServiceItem i = new ServiceItem();
        i.setItemName(name);
        i.setPrice(price);
        return itemRepo.save(i);
    }

    private ServiceRecord makeRecord() {
        ServiceRecord r = new ServiceRecord();
        r.setVehicle(makeVehicle());
        r.setServiceDate(LocalDate.of(2026, 12, 1));
        r.setStatus("Scheduled");
        return recordRepo.save(r);
    }
}
