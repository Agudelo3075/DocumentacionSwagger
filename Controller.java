@RestController
@RequestMapping("/videos")
public class Controller{

    private final UploadVideoUseCase uploadVideoUseCase;
    private final GetVideoUseCase getVideoUseCase;
    private final SearchVideosUseCase searchVideosUseCase;
    private final GetAllVideosUseCase getAllVideosUseCase;
    private final DeleteVideoUseCase deleteVideoUseCase;
    private final UpdateMetaDataUseCase updateMetaDataUseCase;

    public VideoController(UploadVideoUseCase uploadVideoUseCase,
                          GetVideoUseCase getVideoUseCase,
                          SearchVideosUseCase searchVideosUseCase,
                          GetAllVideosUseCase getAllVideosUseCase,
                          DeleteVideoUseCase deleteVideoUseCase,
                          UpdateMetaDataUseCase updateMetaDataUseCase) {
        this.uploadVideoUseCase = uploadVideoUseCase;
        this.getVideoUseCase = getVideoUseCase;
        this.searchVideosUseCase = searchVideosUseCase;
        this.getAllVideosUseCase = getAllVideosUseCase;
        this.deleteVideoUseCase = deleteVideoUseCase;
        this.updateMetaDataUseCase = updateMetaDataUseCase;
    }

    @Operation(summary = "Upload video", description = "upload a video file and metadata")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Video upload successfully",
            content = @io.swagger.v3.oas.annotations.media.Content(schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = VideoResponse.class))),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid Request")
    })
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<VideoResponse> uploadVideo(
        @Parameter(description = "Video metadata") @Valid @ModelAttribute VideoUploadRequest request,
        @Parameter(description = "Video file") @RequestParam("file") MultipartFile file) {

        VideoResponse response = uploadVideoUseCase.uploadVideo(request, file);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "Get video By id", description = "Get a video its id")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Video fetched successfully",
            content = @io.swagger.v3.oas.annotations.media.Content(schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = VideoResponse.class))),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Video not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<VideoResponse> getVideoById(
            @Parameter(description = "Video ID") @PathVariable UUID id) {
        
        VideoResponse response = getVideoUseCase.getById(id);
        
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Update video Metadata", description = "Update title and description of a video")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Video updated successfully",
            content = @io.swagger.v3.oas.annotations.media.Content(schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = VideoResponse.class))),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Video not found")
    })
    @PutMapping("/{id}")
    public ResponseEntity<VideoResponse> updateMetaData(
            @Parameter(description = "Video ID") @PathVariable UUID id,
            @Parameter(description = "Updated video metadata") @Valid @RequestBody VideoUploadRequest request) {
        
        VideoResponse response = updateMetaDataUseCase.updateById(id, request);
        
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Delete video", description = "Delete a video and its associated files")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "204", description = "Video deleted successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Video not found")
    })   
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteVideo(
            @Parameter(description = "Video ID") @PathVariable UUID id) {
        
        deleteVideoUseCase.deleteById(id);
        
        return ResponseEntity.noContent().build();
    }
}