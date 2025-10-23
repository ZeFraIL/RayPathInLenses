package zeev.fraiman.raypathinlenses;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.util.Locale;

import zeev.fraiman.raypathinlenses.model.LensModel;
import zeev.fraiman.raypathinlenses.utils.LensCalculator;

public class StaticRayDiagramFragment extends Fragment {

    private StaticLensView staticLensView;
    private SeekBar focalLengthSeekBar, objectDistanceSeekBar, objectHeightSeekBar;
    private Spinner lensTypeSpinner;
    private TextView resultsTextView;

    private float focalLength = 150f;
    private float objectDistance = 300f;
    private float objectHeight = 50f;
    private String lensType = "converging";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_static_ray_diagram, container, false);

        staticLensView = view.findViewById(R.id.staticLensView);
        focalLengthSeekBar = view.findViewById(R.id.focalLengthSeekBar);
        objectDistanceSeekBar = view.findViewById(R.id.objectDistanceSeekBar);
        objectHeightSeekBar = view.findViewById(R.id.objectHeightSeekBar);
        lensTypeSpinner = view.findViewById(R.id.lensTypeSpinner);
        resultsTextView = view.findViewById(R.id.resultsTextView);

        setupControls();
        updateDiagram();

        return view;
    }

    private void setupControls() {
        focalLengthSeekBar.setProgress((int) focalLength);
        objectDistanceSeekBar.setProgress((int) objectDistance);
        objectHeightSeekBar.setProgress((int) objectHeight);

        SeekBar.OnSeekBarChangeListener seekBarListener = new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    if (seekBar.getId() == R.id.focalLengthSeekBar) {
                        focalLength = progress;
                    } else if (seekBar.getId() == R.id.objectDistanceSeekBar) {
                        objectDistance = progress;
                    } else if (seekBar.getId() == R.id.objectHeightSeekBar) {
                        objectHeight = progress;
                    }
                    updateDiagram();
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        };

        focalLengthSeekBar.setOnSeekBarChangeListener(seekBarListener);
        objectDistanceSeekBar.setOnSeekBarChangeListener(seekBarListener);
        objectHeightSeekBar.setOnSeekBarChangeListener(seekBarListener);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(getContext(),
                R.array.lens_types, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        lensTypeSpinner.setAdapter(adapter);
        lensTypeSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                lensType = parent.getItemAtPosition(position).toString().toLowerCase();
                updateDiagram();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void updateDiagram() {
        LensModel model = new LensModel(focalLength, objectDistance, objectHeight, lensType);
        LensModel resultModel = LensCalculator.calculate(model);

        staticLensView.setLensModel(resultModel);

        String results = String.format(Locale.getDefault(), "v: %.2f, h_i: %.2f, M: %.2f",
                resultModel.getImageDistance(), resultModel.getImageHeight(), resultModel.getMagnification());
        resultsTextView.setText(results);
    }
}
