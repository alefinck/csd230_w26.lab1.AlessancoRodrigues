package csd230.lab1.controllers;

import csd230.lab1.entities.MagazineEntity;
import csd230.lab1.repositories.MagazineEntityRepository;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Magazine REST API", description = "JSON API for managing magazines")
@RestController
@RequestMapping("/api/rest/magazines")
public class MagazineRestController extends AbstractCatalogRestController<MagazineEntity, Long> {

    public MagazineRestController(MagazineEntityRepository repository) {
        super(repository, MagazineNotFoundException::new);
    }

    @PutMapping("/{id}")
    public MagazineEntity replaceMagazine(@RequestBody MagazineEntity newMagazine, @PathVariable Long id) {
        return updateExisting(id, magazine -> {
            magazine.setTitle(newMagazine.getTitle());
            magazine.setPrice(newMagazine.getPrice());
            magazine.setCopies(newMagazine.getCopies());
            magazine.setOrderQty(newMagazine.getOrderQty());
            magazine.setCurrentIssue(newMagazine.getCurrentIssue());
            return magazine;
        });
    }
}