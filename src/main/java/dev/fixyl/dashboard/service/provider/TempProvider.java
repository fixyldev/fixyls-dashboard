package dev.fixyl.dashboard.service.provider;

import static dev.fixyl.dashboard.constant.Paths.SYS_CLASS_HWMON_DIR;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Component;

import dev.fixyl.dashboard.file.PathResolver;
import dev.fixyl.dashboard.util.FileUtils;
import dev.fixyl.dashboard.util.ParseUtils;

@Component
public class TempProvider {

    private static final Pattern TEMP_INPUT_PATTERN = Pattern.compile("^temp(\\d+)_input$");

    private final PathResolver pathResolver;

    public TempProvider(final PathResolver pathResolver) {
        this.pathResolver = pathResolver;
    }

    public List<Temp> getTemps() {
        Path hwmonDir = pathResolver.resolve(SYS_CLASS_HWMON_DIR);

        try (
            Stream<Path> paths = Files.list(hwmonDir);
        ) {
            return paths.filter(Files::isDirectory)
                .map(Path::getFileName)
                .map(Path::toString)
                .filter(filename -> filename.startsWith("hwmon"))
                .flatMap(filename -> readTemps(hwmonDir, filename).stream())
                .toList();
        } catch (IOException _) {
            return List.of();
        }
    }

    private List<Temp> readTemps(final Path hwmonDir, final String hwmonId) {
        Path hwmonSubDir = hwmonDir.resolve(hwmonId);

        @Nullable String name = FileUtils.readFileOrEmpty(
            hwmonSubDir.resolve("name")
        ).orElse(null);

        try (
            Stream<Path> paths = Files.list(hwmonSubDir);
        ) {
            return paths.filter(Files::isRegularFile)
                .map(Path::getFileName)
                .map(Path::toString)
                .mapMulti(this::mapFilenameToTempNumber)
                .<Temp>mapMulti((tempNumber, mapper) ->
                    mapTempNumberToTemps(hwmonSubDir, name, tempNumber, mapper)
                )
                .toList();
        } catch (IOException _) {
            return List.of();
        }
    }

    private void mapTempNumberToTemps(
        final Path hwmonSubDir,
        final @Nullable String name,
        final String tempNumber,
        final Consumer<Temp> mapper
    ) {
        Optional<Long> tempOptional = FileUtils.readFileOrEmpty(
            hwmonSubDir.resolve("temp%s_input".formatted(tempNumber))
        ).flatMap(ParseUtils::parseLongOrEmpty);

        if (tempOptional.isEmpty()) { return; }

        @Nullable String label = FileUtils.readFileOrEmpty(
            hwmonSubDir.resolve("temp%s_label".formatted(tempNumber))
        ).orElse(null);

        mapper.accept(new Temp(
            tempOptional.orElseThrow(),
            name,
            label
        ));
    }

    private void mapFilenameToTempNumber(final String filename, final Consumer<String> mapper) {
        Matcher matcher = TEMP_INPUT_PATTERN.matcher(filename);

        if (matcher.matches()) {
            mapper.accept(matcher.group(1));
        }
    }

    public static record Temp(
        long temp,
        @Nullable String name,
        @Nullable String label
    ) {}

}
