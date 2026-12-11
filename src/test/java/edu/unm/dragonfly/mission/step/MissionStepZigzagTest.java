package edu.unm.dragonfly.mission.step;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import edu.unm.dragonfly.mission.MissionDataHolder;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * @author John Ericksen
 */
public class MissionStepZigzagTest {

    private ObjectMapper mapper;

    @Before
    public void setUp() {
        mapper = new ObjectMapper();
    }

    @Test
    public void testSerializationRoundTrip() throws IOException {
        MissionStep step = new MissionStepZigzag("dragonfly1", 10, 0.005, 463, 5.0);

        String json = mapper.writeValueAsString(step);
        MissionStep result = mapper.readValue(json, MissionStep.class);

        assertTrue(json.contains("\"angleDegrees\":5.0"));
        assertEquals(step, result);
    }

    @Test
    public void testMissingAngleUsesDefault() throws IOException {
        String json = "{\"@type\": \"Zigzag\", \"drone\": \"dragonfly1\", \"offset\": 10.0, \"lambdaValue\": 0.005, \"threshold\": 463.0}";

        MissionStepZigzag result = (MissionStepZigzag) mapper.readValue(json, MissionStep.class);

        assertEquals(MissionStepZigzag.DEFAULT_ANGLE_DEGREES, result.getAngleDegrees(), 0);
        assertEquals(10.0, result.getOffset(), 0);
    }

    @Test
    public void testROSJsonMatchesZigzagMessage() {
        ObjectNode rosJson = new MissionStepZigzag("dragonfly1", 10, 0.005, 463, 30.0).toROSJson(mapper, "dragonfly1");

        assertEquals(MissionStepType.ZIGZAG.getMission_type(), rosJson.get("msg_type").asInt());

        JsonNode data = rosJson.get("zigzag_step");
        List<String> fields = new ArrayList<>();
        for (Iterator<String> names = data.fieldNames(); names.hasNext(); ) {
            fields.add(names.next());
        }

        assertEquals(List.of("offset", "lambda_value", "threshold", "angle_degrees"), fields);
        assertEquals(30.0, data.get("angle_degrees").asDouble(), 0);
    }

    @Test
    public void testFiestaMissionAngles() throws IOException {
        assertAngles("missions/fiesta_zigzag_30_dual.mission", 30.0);
        assertAngles("missions/fiesta_zigzag_5_dual.mission", 5.0);
        assertAngles("missions/fiesta_zigzag_single.mission", MissionStepZigzag.DEFAULT_ANGLE_DEGREES);
    }

    private void assertAngles(String path, double angleDegrees) throws IOException {
        MissionDataHolder holder = mapper.readValue(new File(path), MissionDataHolder.class);

        int zigzagSteps = 0;
        for (MissionStep step : holder.getSteps()) {
            if (step instanceof MissionStepZigzag) {
                assertEquals(path, angleDegrees, ((MissionStepZigzag) step).getAngleDegrees(), 0);
                zigzagSteps++;
            }
        }
        assertTrue(path, zigzagSteps > 0);
    }
}
