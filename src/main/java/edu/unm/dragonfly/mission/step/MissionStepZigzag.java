package edu.unm.dragonfly.mission.step;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import edu.unm.dragonfly.Fixture;

import java.util.Objects;

/**
 * @author John Ericksen
 */
public class MissionStepZigzag implements MissionStep {

    private final String drone;
    private final double offset;
    private final double lambdaValue;
    private final double threshold;

    @JsonCreator
    public MissionStepZigzag(@JsonProperty("drone") String drone,
                             @JsonProperty("offset") double offset,
                             @JsonProperty("lambdaValue") double lambdaValue,
                             @JsonProperty("threshold") double threshold) {
        this.drone = drone;
        this.offset = offset;
        this.lambdaValue = lambdaValue;
        this.threshold = threshold;
    }

    public String getDrone() {
        return drone;
    }

    public double getOffset() {
        return offset;
    }

    public double getThreshold() {
        return threshold;
    }

    public double getLambdaValue() {
        return lambdaValue;
    }

    @Override
    public boolean references(Fixture fixture) {
        return false;
    }

    @Override
    public boolean appliesTo(String name) {
        return this.drone.equals(name);
    }

    @Override
    public ObjectNode toROSJson(ObjectMapper mapper, String droneName) {
        ObjectNode zigzag = mapper.createObjectNode();

        zigzag.put("msg_type", MissionStepType.ZIGZAG.getMission_type());
        ObjectNode data = zigzag.putObject("zigzag_step");

        data.put("offset", offset);
        data.put("lambda_value", lambdaValue);
        data.put("threshold", threshold);

        return zigzag;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        MissionStepZigzag that = (MissionStepZigzag) o;
        return Double.compare(offset, that.offset) == 0 && Double.compare(lambdaValue, that.lambdaValue) == 0 && Double.compare(threshold, that.threshold) == 0 && Objects.equals(drone, that.drone);
    }

    @Override
    public int hashCode() {
        int result = Objects.hashCode(drone);
        result = 31 * result + Double.hashCode(offset);
        result = 31 * result + Double.hashCode(lambdaValue);
        result = 31 * result + Double.hashCode(threshold);
        return result;
    }

    @Override
    public String toString() {
        return "MissionStepZigzag{" +
                "drone='" + drone + '\'' +
                ", offset=" + offset +
                ", lambdaValue=" + lambdaValue +
                ", threshold=" + threshold +
                '}';
    }
}
