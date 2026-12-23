package com.corridor.office.spaces.application;

import static org.assertj.core.api.Assertions.assertThat;

import com.corridor.office.TestcontainersConfiguration;
import com.corridor.office.common.security.CurrentUser;
import com.corridor.office.common.security.Role;
import com.corridor.office.identity.infrastructure.UserRepository;
import com.corridor.office.spaces.SpaceCatalog;
import jakarta.persistence.EntityManagerFactory;
import java.util.UUID;
import java.util.function.Supplier;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;

/** The room and office lists name each room's building, which must not cost a query per floor. */
@SpringBootTest(
        properties = {
            "spring.flyway.locations=classpath:db/migration,classpath:db/seed",
            "spring.flyway.out-of-order=true",
            "spring.jpa.properties.hibernate.generate_statistics=true"
        })
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("test")
class SpaceQueryCountIntegrationTest {

    @Autowired
    SpaceCatalog catalog;

    @Autowired
    OfficeAssignmentService offices;

    @Autowired
    CampusQuery campus;

    @Autowired
    UserRepository users;

    @Autowired
    EntityManagerFactory entityManagerFactory;

    private Statistics statistics;
    private CurrentUser hr;

    @BeforeEach
    void setUp() {
        statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        var admin = users.findByEmail("admin@corridor.local").orElseThrow();
        hr = new CurrentUser(admin.id(), admin.organization().id(), Role.HR);
    }

    private long statementsFor(Supplier<?> work) {
        statistics.clear();
        assertThat(work.get()).isNotNull();
        return statistics.getPrepareStatementCount();
    }

    @Test
    void shouldListBookableRoomsInTwoQueries() {
        assertThat(catalog.bookableRooms(hr.organizationId())).isNotEmpty();

        assertThat(statementsFor(() -> catalog.bookableRooms(hr.organizationId())))
                .isLessThanOrEqualTo(2);
    }

    @Test
    @WithMockUser(roles = "HR")
    void shouldListOfficesInTwoQueries() {
        assertThat(offices.list(hr)).isNotEmpty();

        assertThat(statementsFor(() -> offices.list(hr))).isLessThanOrEqualTo(2);
    }

    @Test
    void shouldTellWhetherAFloorIsInTheCompanyWithOneQuery() {
        var floorId =
                campus.campus(hr).buildings().getFirst().floors().getFirst().id();

        assertThat(statementsFor(() -> catalog.hasFloor(hr.organizationId(), floorId)))
                .isEqualTo(1);
        assertThat(catalog.hasFloor(hr.organizationId(), floorId)).isTrue();
        assertThat(catalog.hasFloor(UUID.randomUUID(), floorId)).isFalse();
        assertThat(catalog.hasFloor(hr.organizationId(), UUID.randomUUID())).isFalse();
    }
}
