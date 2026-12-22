package com.trongdang.fucarrentingsystem.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.trongdang.fucarrentingsystem.TestData;
import com.trongdang.fucarrentingsystem.entity.Account;
import com.trongdang.fucarrentingsystem.entity.Car;
import com.trongdang.fucarrentingsystem.entity.CarRental;
import com.trongdang.fucarrentingsystem.entity.Customer;
import com.trongdang.fucarrentingsystem.entity.Role;
import com.trongdang.fucarrentingsystem.repository.CarRentingRepository;
import com.trongdang.fucarrentingsystem.repository.CarRepository;
import com.trongdang.fucarrentingsystem.repository.CustomerRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SecurityFixesTest {
    @Autowired
    MockMvc mvc;
    @Autowired
    CustomerRepository customers;
    @Autowired
    CarRepository cars;
    @Autowired
    CarRentingRepository rentals;
    @Autowired
    PasswordEncoder passwordEncoder;

    private Customer alice;
    private Customer victim;
    private Car car;

    @BeforeEach
    void setUp() {
        rentals.deleteAll();
        customers.deleteAll();
        alice = customers.save(customer("alice@example.com"));
        victim = customers.save(customer("victim@example.com"));
        car = cars.save(TestData.car(null, TestData.producer(), 500_000));
    }

    /** Regression: customerId came from a hidden form field, so it could be changed. */
    @Test
    void bookingIsAlwaysMadeForTheSignedInCustomer() throws Exception {
        LocalDate start = LocalDate.now().plusDays(1);

        mvc.perform(post("/rentals/create")
                        .with(user("alice@example.com").roles("CUSTOMER"))
                        .sessionAttr("customer", alice)
                        .param("customerId", victim.getCustomerId().toString())
                        .param("carId", car.getCarId().toString())
                        .param("startDate", start.toString())
                        .param("endDate", start.plusDays(2).toString()))
                .andExpect(status().isOk());

        List<CarRental> all = rentals.findAll();
        assertThat(all).hasSize(1);
        assertThat(all.get(0).getCustomer().getCustomerId()).isEqualTo(alice.getCustomerId());
    }

    /** Regression: accounts created by an admin used the phone number as password. */
    @Test
    void adminCreatedCustomerGetsRandomPasswordNotPhoneNumber() throws Exception {
        String page = mvc.perform(post("/admin/customers/create")
                        .with(user("admin@example.com").roles("ADMIN"))
                        // Session values the admin dashboard normally sets before this page is opened
                        .sessionAttr("statics", Map.of("numberOfCars", 1L, "numberOfCustomers", 2L, "numberOfTransactions", 0L))
                        .sessionAttr("size", 2L)
                        .sessionAttr("currentCursor", 1L)
                        .sessionAttr("customers", List.of())
                        .param("customerName", "New Customer")
                        .param("phone", "0912345678")
                        .param("dateOfBirth", "2000-01-01")
                        .param("idCardNumber", "001200000001")
                        .param("licenseNumber", "B2-000002")
                        .param("licenseIssueDate", "2020-01-01")
                        .param("email", "new@example.com"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        Matcher shown = Pattern.compile("Temporary password: ([A-Za-z0-9]+)").matcher(page);
        assertThat(shown.find()).as("temporary password is shown to the admin").isTrue();

        Customer created = customers.findByEmail("new@example.com");
        assertThat(created.isAccountActive()).as("new customers start active").isTrue();
        String storedHash = created.getPassword();
        assertThat(passwordEncoder.matches("0912345678", storedHash)).isFalse();
        assertThat(passwordEncoder.matches(shown.group(1), storedHash)).isTrue();
    }

    /** Regression: deleting a customer only sets is_active = false, but login never checked it. */
    @Test
    void deactivatedCustomerCannotLogIn() throws Exception {
        alice.setPassword(passwordEncoder.encode("secret-pass"));
        alice = customers.save(alice);

        mvc.perform(formLogin("/login").user("alice@example.com").password("secret-pass"))
                .andExpect(redirectedUrl("/"));

        alice.setActive(false);
        customers.save(alice);

        mvc.perform(formLogin("/login").user("alice@example.com").password("secret-pass"))
                .andExpect(unauthenticated())
                .andExpect(redirectedUrl("/login"));
    }

    private static Customer customer(String email) {
        Customer customer = TestData.customer(null);
        customer.setEmail(email);
        Account account = new Account();
        account.setName(email);
        account.setRole(Role.CUSTOMER);
        customer.setAccount(account);
        return customer;
    }
}
