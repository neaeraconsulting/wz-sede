package wyo.dot.conadmin.security;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

public record AuthSession(
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED) boolean authenticated,
    @Schema(types = {"string", "null"}) String displayName,
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED) List<AppRole> roles,
    @Schema(types = {"string", "null"}) String loginUrl) {}
