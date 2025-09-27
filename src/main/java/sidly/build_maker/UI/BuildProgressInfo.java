package sidly.build_maker.UI;

import sidly.build_maker.build.BuildInfo;
import sidly.build_maker.build.BuildParameterList;

import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BuildProgressInfo {
    public static Map<Integer, BuildProgressInfo> allBuilds = new HashMap<>();

    private String progress = "";
    private final BuildParameterList buildParams;
    private final BuildInfo buildInfo;
    private final Runnable showButton;
    private final List<String> attempts = new ArrayList<>();

    public BuildProgressInfo(BuildParameterList buildParams, BuildInfo buildInfo, Runnable showButton) {
        this.buildParams = buildParams;
        this.buildInfo = buildInfo;
        this.showButton = showButton;
    }

    public String getHtml() {
        StringBuilder sb = new StringBuilder();

        sb.append("<span style='color:white;'> [").append(buildInfo.getId())
                .append("] Generating build (").append(progress).append(") ")
                .append(ScreenCreator.appendClickable(null, "Show", Color.BLUE, showButton))
                .append("</span><br>");
        sb.append("<span style='color:white;'> [").append(buildParams).append("</span><br>");
        sb.append("<span style='color:white;'> [").append(buildInfo).append("</span><br>");

        for (String attempt : attempts) {
            sb.append(attempt).append("<br>");
        }


        return sb.toString().replace("\n", "<br>");
    }

    public static void setProgress(int id, String progress) {
        allBuilds.get(id).progress = progress;
    }

    public static void addAAttempt(int id, String value) {
        allBuilds.get(id).attempts.add(value);
    }

    public static String getAll() {
        StringBuilder sb = new StringBuilder();

        for (Map.Entry<Integer, BuildProgressInfo> entry : allBuilds.entrySet()) {
            sb.append(entry.getValue().getHtml()).append("<br>");
        }

        return sb.toString();
    }
}
