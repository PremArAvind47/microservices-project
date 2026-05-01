package movie_streaming_service.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.util.logging.Level;
import java.util.logging.Logger;

@RestController
@RequestMapping("/stream")
public class MovieStreamController {

    public static final String VIDEO_DIRECTORY = "F:\\Stream\\";
    public static final Logger log = Logger.getLogger(MovieStreamController.class.getName());

    @Autowired
    private MovieCatalogService movieCatalogService;

    @GetMapping("/{videoPath}")
    public ResponseEntity<InputStreamResource> streamVideo(
            @PathVariable String videoPath) throws FileNotFoundException {

        File file = new File(VIDEO_DIRECTORY + videoPath);

        if (!file.exists()) {
            return ResponseEntity.notFound().build();
        }

        InputStreamResource resource =
                new InputStreamResource(new FileInputStream(file));

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline;filename=" + file.getName())
                .contentType(MediaType.parseMediaType("video/mp4"))
                .contentLength(file.length())
                .body(resource);
    }

    @GetMapping("/with-id/{videoInfoId}")
    public ResponseEntity<InputStreamResource> streamVideoById(@PathVariable Long videoInfoId) throws FileNotFoundException {

        String moviePath = movieCatalogService.getMoviePath(videoInfoId);

        log.log(Level.INFO, "Resolved movie path = {0}", moviePath);

        return streamVideo(moviePath);
    }
}