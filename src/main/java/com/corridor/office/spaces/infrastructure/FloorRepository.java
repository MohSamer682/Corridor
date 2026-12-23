package com.corridor.office.spaces.infrastructure;

import com.corridor.office.spaces.domain.Floor;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface FloorRepository extends JpaRepository<Floor, UUID> {

    @Query("select f from Floor f where f.id = :id and f.building.organizationId = :organizationId")
    Optional<Floor> findInOrganization(UUID id, UUID organizationId);

    @Query("select count(f) > 0 from Floor f where f.id = :id and f.building.organizationId = :organizationId")
    boolean existsInOrganization(UUID id, UUID organizationId);

    /** Floors with their building, for lists that show "Building · L2" without a query per floor. */
    @EntityGraph(attributePaths = "building")
    List<Floor> findWithBuildingByIdIn(Collection<UUID> ids);
}
