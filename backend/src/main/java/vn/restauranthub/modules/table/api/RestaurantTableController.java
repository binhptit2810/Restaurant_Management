package vn.restauranthub.modules.table.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.restauranthub.modules.table.service.RestaurantTableQueryService;

@RestController
@RequestMapping("/api/restaurant-tables")
@Tag(name = "Table", description = "Restaurant table layout, dining sessions, and reservations")
public class RestaurantTableController {

    private final RestaurantTableQueryService tableQueryService;

    public RestaurantTableController(RestaurantTableQueryService tableQueryService) {
        this.tableQueryService = tableQueryService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")
    @Operation(summary = "List active restaurant tables (ADMIN and RECEPTIONIST only)")
    public ResponseEntity<List<RestaurantTableResponse>> listTables() {
        return ResponseEntity.ok(tableQueryService.listActiveTables());
    }
}
