package kurban.softwareProducts.release.web;

import kurban.softwareProducts.release.service.ReleaseService;
import kurban.softwareProducts.release.web.request.CreateReleaseRequest;
import kurban.softwareProducts.release.web.request.UpdateReleaseRequest;
import kurban.softwareProducts.release.web.response.ReleaseResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/releases")
@RequiredArgsConstructor
public class ReleaseController {
    private final ReleaseService releaseService;

    @GetMapping
    public List<ReleaseResponse> getReleases() {
        return releaseService.getReleases();
    }

    @GetMapping("/{releaseId}")
    public ReleaseResponse getRelease(@PathVariable Long releaseId){
        return releaseService.getRelease(releaseId);
    }

    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    public ReleaseResponse createRelease(@RequestBody CreateReleaseRequest request) {
        return releaseService.createRelease(request);
    }

    @PatchMapping("/{releaseId}")
    public ReleaseResponse updateRelease(@PathVariable Long releaseId, @RequestBody UpdateReleaseRequest request) {
        return releaseService.updateRelease(releaseId, request);
    }

    @PatchMapping("/{releaseId}/publish")
    public void publishRelease(@PathVariable Long releaseId){
        releaseService.publishRelease(releaseId);
    }


    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping("/{releaseId}")
    public void deleteRelease(@PathVariable Long releaseId) {
        releaseService.deleteRelease(releaseId);
    }
}
