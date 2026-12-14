package csd230.lab1.controllers;

import csd230.lab1.entities.DiscMagEntity;
import csd230.lab1.repositories.DiscMagEntityRepository;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Disc Magazine REST API", description = "JSON API for managing disc magazines")
@RestController
@RequestMapping("/api/rest/discmags")
public class DiscMagRestController extends AbstractCatalogRestController<DiscMagEntity, Long> {

    public DiscMagRestController(DiscMagEntityRepository repository) {
        super(repository, DiscMagNotFoundException::new);
    }

    @PutMapping("/{id}")
    public DiscMagEntity replaceDiscMag(@RequestBody DiscMagEntity newDiscMag, @PathVariable Long id) {
        return updateExisting(id, discMag -> {
            discMag.setTitle(newDiscMag.getTitle());
            discMag.setPrice(newDiscMag.getPrice());
            discMag.setCopies(newDiscMag.getCopies());
            discMag.setOrderQty(newDiscMag.getOrderQty());
            discMag.setCurrentIssue(newDiscMag.getCurrentIssue());
            discMag.setHasDisc(newDiscMag.getHasDisc());
            return discMag;
        });
    }
}