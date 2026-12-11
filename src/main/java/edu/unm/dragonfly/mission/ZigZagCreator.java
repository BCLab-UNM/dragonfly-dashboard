package edu.unm.dragonfly.mission;

import edu.unm.dragonfly.mission.step.MissionStep;
import edu.unm.dragonfly.mission.step.MissionStepSketch;
import edu.unm.dragonfly.mission.step.MissionStepZigzag;
import javafx.collections.FXCollections;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;

import java.util.List;

/**
 * @author John Ericksen
 */
public class ZigZagCreator implements MissionStepCreator {

    private final ComboBox<String> droneSelection;
    private TextField offset;
    private TextField lambdaValue;
    private TextField threshold;
    private TextField angleDegrees;

    public ZigZagCreator(List<String> drones) {
        this.droneSelection = new ComboBox<>(FXCollections.observableList(drones));
    }

    @Override
    public void create(GridPane grid) {

        offset = new TextField();
        threshold = new TextField();
        lambdaValue = new TextField();
        angleDegrees = new TextField();

        offset.setText("10");
        threshold.setText("425");
        lambdaValue.setText("0.1");
        angleDegrees.setText(Double.toString(MissionStepZigzag.DEFAULT_ANGLE_DEGREES));

        GridUtil.builder(grid).increment()
                .add("Drone:", droneSelection)
                .add("ε offset:", offset)
                .add("lambda:", lambdaValue)
                .add("Threshold:", threshold)
                .add("Angle (°):", angleDegrees);
    }

    @Override
    public MissionStep build() {
        return new MissionStepZigzag(droneSelection.getSelectionModel().getSelectedItem(),
                Double.parseDouble(offset.getText()),
                Double.parseDouble(lambdaValue.getText()),
                Double.parseDouble(threshold.getText()),
                Double.parseDouble(angleDegrees.getText()));
    }
}