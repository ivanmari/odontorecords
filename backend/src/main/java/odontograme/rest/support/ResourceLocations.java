package odontograme.rest.support;

import org.springframework.http.ResponseEntity;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

/**
 * Builds the {@code Location} header of resources created by the REST controllers.
 */
public final class ResourceLocations {

    private ResourceLocations() {
    }

    public static URI ofCurrentRequest(Object id) {
        return ServletUriComponentsBuilder
                .fromCurrentRequest().path("/{id}")
                .buildAndExpand(id).toUri();
    }

    public static ResponseEntity<?> created(Object id) {
        return ResponseEntity.created(ofCurrentRequest(id)).build();
    }
}
