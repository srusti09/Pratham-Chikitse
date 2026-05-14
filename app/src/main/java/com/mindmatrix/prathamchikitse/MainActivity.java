package com.mindmatrix.prathamchikitse;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity implements TextToSpeech.OnInitListener {
    private static final int RED = Color.rgb(180, 35, 24);
    private static final int GREEN = Color.rgb(17, 97, 73);
    private static final int INK = Color.rgb(23, 32, 42);
    private static final int PAPER = Color.rgb(255, 248, 238);

    private final List<Emergency> emergencies = new ArrayList<>();
    private TextToSpeech tts;
    private boolean kannada = false;
    private int selectedIndex = 0;
    private int stepIndex = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        tts = new TextToSpeech(this, this);
        seedData();
        showHome();
    }

    @Override
    public void onInit(int status) {
        if (status == TextToSpeech.SUCCESS) {
            tts.setLanguage(new Locale("kn", "IN"));
        }
    }

    @Override
    protected void onDestroy() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        super.onDestroy();
    }

    private void showHome() {
        LinearLayout root = baseRoot();
        TextView title = title("Pratham Chikitse");
        title.setTextSize(30);
        root.addView(title);
        root.addView(label(kannada ? "ತುರ್ತು ಪರಿಸ್ಥಿತಿಯನ್ನು ಆಯ್ಕೆಮಾಡಿ" : "Choose an emergency"));

        LinearLayout actions = row();
        Button language = button(kannada ? "English" : "ಕನ್ನಡ", GREEN);
        language.setOnClickListener(v -> {
            kannada = !kannada;
            showHome();
        });
        Button hospitals = button(kannada ? "ಆಸ್ಪತ್ರೆಗಳು" : "Hospitals", INK);
        hospitals.setOnClickListener(v -> showHospitals());
        actions.addView(language, weightParams());
        actions.addView(hospitals, weightParams());
        root.addView(actions);

        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(2);
        grid.setUseDefaultMargins(true);
        for (int i = 0; i < emergencies.size(); i++) {
            int index = i;
            Button tile = button(emergencies.get(i).name(kannada), RED);
            tile.setTextSize(17);
            tile.setMinHeight(dp(92));
            tile.setOnClickListener(v -> {
                selectedIndex = index;
                stepIndex = 0;
                showEmergency();
            });
            grid.addView(tile, new ViewGroupParams(0, dp(104), 1f));
        }
        root.addView(grid);
        setContentView(wrap(root));
    }

    private void showEmergency() {
        Emergency item = emergencies.get(selectedIndex);
        LinearLayout root = baseRoot();
        root.addView(topBar(item.name(kannada)));

        TextView counter = label((stepIndex + 1) + " / " + item.steps.size());
        counter.setGravity(Gravity.CENTER);
        root.addView(counter);

        TextView step = title(item.steps.get(stepIndex).text(kannada));
        step.setTextSize(24);
        step.setPadding(dp(12), dp(20), dp(12), dp(20));
        step.setBackgroundColor(Color.WHITE);
        root.addView(step);

        Button audio = button(kannada ? "ಓದಿ" : "Read aloud", GREEN);
        audio.setMinHeight(dp(68));
        audio.setOnClickListener(v -> speak(item.steps.get(stepIndex).text(kannada)));
        root.addView(audio);

        LinearLayout nav = row();
        Button previous = button(kannada ? "ಹಿಂದೆ" : "Previous", INK);
        previous.setEnabled(stepIndex > 0);
        previous.setOnClickListener(v -> {
            stepIndex--;
            showEmergency();
        });
        Button next = button(kannada ? "ಮುಂದೆ" : "Next", RED);
        next.setEnabled(stepIndex < item.steps.size() - 1);
        next.setOnClickListener(v -> {
            stepIndex++;
            showEmergency();
        });
        nav.addView(previous, weightParams());
        nav.addView(next, weightParams());
        root.addView(nav);

        root.addView(section(kannada ? "ಮಾಡಿ" : "Do", item.dos(kannada), GREEN));
        root.addView(section(kannada ? "ಮಾಡಬೇಡಿ" : "Don't", item.donts(kannada), RED));
        setContentView(wrap(root));
    }

    private void showHospitals() {
        LinearLayout root = baseRoot();
        root.addView(topBar(kannada ? "ಹತ್ತಿರದ ತುರ್ತು ಕೇಂದ್ರಗಳು" : "Nearest emergency centers"));
        String[] hospitals = {
            "City Emergency Care - 1.2 km - 108",
            "District General Hospital - 2.4 km - 080-22220000",
            "Primary Health Centre - 3.1 km - 080-11112222"
        };
        for (String hospital : hospitals) {
            TextView card = label(hospital);
            card.setTextSize(20);
            card.setPadding(dp(16), dp(16), dp(16), dp(16));
            card.setBackgroundColor(Color.WHITE);
            root.addView(card);
        }
        setContentView(wrap(root));
    }

    private LinearLayout topBar(String text) {
        LinearLayout bar = row();
        Button back = button("<", INK);
        back.setTextSize(28);
        back.setOnClickListener(v -> showHome());
        TextView heading = title(text);
        heading.setTextSize(24);
        bar.addView(back, new LinearLayout.LayoutParams(dp(72), dp(64)));
        bar.addView(heading, weightParams());
        return bar;
    }

    private void speak(String text) {
        if (tts != null) {
            tts.setLanguage(kannada ? new Locale("kn", "IN") : Locale.ENGLISH);
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "first_aid_step");
        }
    }

    private TextView section(String heading, String body, int color) {
        TextView text = label(heading + "\n" + body);
        text.setTextSize(19);
        text.setTextColor(color);
        text.setBackgroundColor(Color.WHITE);
        text.setPadding(dp(16), dp(16), dp(16), dp(16));
        return text;
    }

    private LinearLayout baseRoot() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(14), dp(16), dp(14), dp(16));
        root.setBackgroundColor(PAPER);
        return root;
    }

    private ScrollView wrap(View content) {
        ScrollView scroll = new ScrollView(this);
        scroll.addView(content);
        return scroll;
    }

    private LinearLayout row() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER);
        return row;
    }

    private TextView title(String text) {
        TextView view = label(text);
        view.setTextColor(INK);
        view.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        return view;
    }

    private TextView label(String text) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(18);
        view.setTextColor(INK);
        view.setPadding(dp(8), dp(8), dp(8), dp(8));
        return view;
    }

    private Button button(String text, int color) {
        Button button = new Button(this);
        button.setText(text);
        button.setTextColor(Color.WHITE);
        button.setTextSize(16);
        button.setAllCaps(false);
        button.setBackgroundColor(color);
        return button;
    }

    private LinearLayout.LayoutParams weightParams() {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        params.setMargins(dp(4), dp(4), dp(4), dp(4));
        return params;
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    private static class ViewGroupParams extends GridLayout.LayoutParams {
        ViewGroupParams(int width, int height, float weight) {
            super();
            this.width = width;
            this.height = height;
            this.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, weight);
            setMargins(4, 4, 4, 4);
        }
    }

    private void seedData() {
        add("Snake Bite", "ಹಾವು ಕಡಿತ", "Keep the person still and calm.", "ವ್ಯಕ್ತಿಯನ್ನು ಶಾಂತವಾಗಿ ಇಟ್ಟುಕೊಳ್ಳಿ.", "Remove rings or tight items near the bite.", "ಕಡಿತದ ಹತ್ತಿರ ಇರುವ ಬಿಗಿಯಾದ ವಸ್ತುಗಳನ್ನು ತೆಗೆಯಿರಿ.", "Reach medical help immediately.", "ತಕ್ಷಣ ವೈದ್ಯಕೀಯ ಸಹಾಯ ಪಡೆಯಿರಿ.", "Keep limb still. Call 108.", "ಅಂಗವನ್ನು ಅಲುಗಾಡಿಸಬೇಡಿ. 108 ಕರೆ ಮಾಡಿ.", "Do not cut, suck, or tie tightly.", "ಕತ್ತರಿಸಬೇಡಿ, ಹೀರಬೇಡಿ, ಬಿಗಿಯಾಗಿ ಕಟ್ಟಬೇಡಿ.");
        add("Choking", "ಉಸಿರುಗಟ್ಟಿಕೆ", "Ask if the person can cough or speak.", "ವ್ಯಕ್ತಿ ಕೆಮ್ಮಬಹುದೇ ಅಥವಾ ಮಾತನಾಡಬಹುದೇ ಎಂದು ಕೇಳಿ.", "Give firm back blows if breathing is blocked.", "ಉಸಿರು ತಡೆದಿದ್ದರೆ ಬೆನ್ನಿಗೆ ದೃಢವಾಗಿ ಹೊಡೆತ ನೀಡಿ.", "Call emergency help if it does not clear.", "ಸರಿಯಾಗದಿದ್ದರೆ ತುರ್ತು ಸಹಾಯಕ್ಕೆ ಕರೆ ಮಾಡಿ.", "Act fast. Keep checking breathing.", "ವೇಗವಾಗಿ ಕ್ರಮ ಕೈಗೊಳ್ಳಿ. ಉಸಿರಾಟ ನೋಡುತ್ತಿರಿ.", "Do not put fingers blindly in the mouth.", "ಬಾಯಿಗೆ ಅಂದಾಜಿನಲ್ಲಿ ಬೆರಳು ಹಾಕಬೇಡಿ.");
        add("Burn", "ಸುಟ್ಟ ಗಾಯ", "Cool the burn under clean running water.", "ಸುಟ್ಟ ಭಾಗವನ್ನು ಸ್ವಚ್ಛ ನೀರಿನಡಿ ತಂಪಾಗಿಸಿ.", "Remove tight items before swelling starts.", "ಊತ ಬರುವ ಮೊದಲು ಬಿಗಿಯಾದ ವಸ್ತುಗಳನ್ನು ತೆಗೆಯಿರಿ.", "Cover with clean cloth.", "ಸ್ವಚ್ಛ ಬಟ್ಟೆಯಿಂದ ಮುಚ್ಚಿ.", "Cool for 20 minutes if possible.", "ಸಾಧ್ಯವಾದರೆ 20 ನಿಮಿಷ ತಂಪಾಗಿಸಿ.", "Do not apply toothpaste, oil, or ice.", "ಟೂತ್ ಪೇಸ್ಟ್, ಎಣ್ಣೆ ಅಥವಾ ಐಸ್ ಹಾಕಬೇಡಿ.");
        add("Heart Attack", "ಹೃದಯಾಘಾತ", "Make the person sit and rest.", "ವ್ಯಕ್ತಿಯನ್ನು ಕುಳ್ಳಿರಿಸಿ ವಿಶ್ರಾಂತಿ ಕೊಡಿಸಿ.", "Call 108 immediately.", "ತಕ್ಷಣ 108 ಗೆ ಕರೆ ಮಾಡಿ.", "Loosen tight clothing and monitor breathing.", "ಬಿಗಿಯಾದ ಬಟ್ಟೆ ಸಡಿಲಿಸಿ, ಉಸಿರಾಟ ಗಮನಿಸಿ.", "Stay calm and keep the person still.", "ಶಾಂತವಾಗಿರಿ ಮತ್ತು ವ್ಯಕ್ತಿಯನ್ನು ಅಲುಗಾಡಿಸಬೇಡಿ.", "Do not let the person walk or drive.", "ವ್ಯಕ್ತಿ ನಡೆಯಲು ಅಥವಾ ವಾಹನ ಓಡಿಸಲು ಬಿಡಬೇಡಿ.");
        add("Fracture", "ಮೂಳೆ ಮುರಿತ", "Keep the injured part still.", "ಗಾಯವಾದ ಭಾಗವನ್ನು ಅಲುಗಾಡಿಸಬೇಡಿ.", "Support it with cloth or a splint.", "ಬಟ್ಟೆ ಅಥವಾ ಸ್ಪ್ಲಿಂಟ್ ಸಹಾಯದಿಂದ ಬೆಂಬಲಿಸಿ.", "Go to hospital for an X-ray.", "ಎಕ್ಸ್-ರೇಗಾಗಿ ಆಸ್ಪತ್ರೆಗೆ ಹೋಗಿ.", "Apply cold pack wrapped in cloth.", "ಬಟ್ಟೆಯಲ್ಲಿ ಸುತ್ತಿದ ತಂಪು ಪ್ಯಾಕ್ ಬಳಸಿ.", "Do not push bones back into place.", "ಮೂಳೆಯನ್ನು ಬಲವಂತವಾಗಿ ಸರಿಪಡಿಸಬೇಡಿ.");
        add("Bleeding", "ರಕ್ತಸ್ರಾವ", "Press the wound with clean cloth.", "ಗಾಯದ ಮೇಲೆ ಸ್ವಚ್ಛ ಬಟ್ಟೆಯಿಂದ ಒತ್ತಿರಿ.", "Raise the injured part if possible.", "ಸಾಧ್ಯವಾದರೆ ಗಾಯವಾದ ಭಾಗವನ್ನು ಮೇಲಕ್ಕೆ ಇಡಿ.", "Call help if bleeding is heavy.", "ರಕ್ತಸ್ರಾವ ಹೆಚ್ಚು ಇದ್ದರೆ ಸಹಾಯಕ್ಕೆ ಕರೆ ಮಾಡಿ.", "Keep steady pressure.", "ನಿರಂತರ ಒತ್ತಡ ಇಡಿ.", "Do not remove soaked cloth; add another layer.", "ಒದ್ದೆಯಾದ ಬಟ್ಟೆ ತೆಗೆಯಬೇಡಿ; ಇನ್ನೊಂದು ಪದರ ಹಾಕಿ.");
        add("Electric Shock", "ವಿದ್ಯುತ್ ಶಾಕ್", "Switch off power before touching the person.", "ವ್ಯಕ್ತಿಯನ್ನು ಮುಟ್ಟುವ ಮೊದಲು ವಿದ್ಯುತ್ ಆರಿಸಿ.", "Call emergency help.", "ತುರ್ತು ಸಹಾಯಕ್ಕೆ ಕರೆ ಮಾಡಿ.", "Check breathing after the area is safe.", "ಸ್ಥಳ ಸುರಕ್ಷಿತವಾದ ನಂತರ ಉಸಿರಾಟ ಪರಿಶೀಲಿಸಿ.", "Use dry non-metal object to move wire.", "ತಂತಿ ಸರಿಸಲು ಒಣ ಲೋಹವಲ್ಲದ ವಸ್ತು ಬಳಸಿ.", "Do not touch while current is active.", "ವಿದ್ಯುತ್ ಇರುವಾಗ ಮುಟ್ಟಬೇಡಿ.");
        add("Stroke", "ಪಾರ್ಶ್ವವಾಯು", "Check face drooping, arm weakness, speech trouble.", "ಮುಖ ವಂಗುವುದು, ಕೈ ದುರ್ಬಲತೆ, ಮಾತಿನ ತೊಂದರೆ ಪರಿಶೀಲಿಸಿ.", "Note the time symptoms started.", "ಲಕ್ಷಣಗಳು ಶುರುವಾದ ಸಮಯ ಗಮನಿಸಿ.", "Call 108 immediately.", "ತಕ್ಷಣ 108 ಗೆ ಕರೆ ಮಾಡಿ.", "Keep the person resting safely.", "ವ್ಯಕ್ತಿಯನ್ನು ಸುರಕ್ಷಿತವಾಗಿ ವಿಶ್ರಾಂತಿಯಲ್ಲಿ ಇಡಿ.", "Do not give food or drink.", "ಆಹಾರ ಅಥವಾ ಪಾನೀಯ ಕೊಡಬೇಡಿ.");
        add("Seizure", "ಅಪಸ್ಮಾರ", "Move sharp objects away.", "ತೀಕ್ಷ್ಣ ವಸ್ತುಗಳನ್ನು ದೂರ ಮಾಡಿ.", "Turn the person gently to one side.", "ವ್ಯಕ್ತಿಯನ್ನು ನಿಧಾನವಾಗಿ ಬದಿಗೆ ತಿರುಗಿಸಿ.", "Call help if seizure lasts over 5 minutes.", "5 ನಿಮಿಷಕ್ಕಿಂತ ಹೆಚ್ಚು ಇದ್ದರೆ ಸಹಾಯಕ್ಕೆ ಕರೆ ಮಾಡಿ.", "Protect the head.", "ತಲೆಯನ್ನು ರಕ್ಷಿಸಿ.", "Do not hold them down or put anything in mouth.", "ಹಿಡಿದುಕೊಳ್ಳಬೇಡಿ ಅಥವಾ ಬಾಯಿಗೆ ಏನೂ ಹಾಕಬೇಡಿ.");
        add("Drowning", "ಮುಳುಗುವುದು", "Call for help and remove from water safely.", "ಸಹಾಯಕ್ಕೆ ಕರೆ ಮಾಡಿ, ಸುರಕ್ಷಿತವಾಗಿ ನೀರಿನಿಂದ ಹೊರತೆಗೆಡಿ.", "Check breathing.", "ಉಸಿರಾಟ ಪರಿಶೀಲಿಸಿ.", "Start CPR if trained and not breathing.", "ತರಬೇತಿ ಇದ್ದರೆ ಮತ್ತು ಉಸಿರಿಲ್ಲದಿದ್ದರೆ CPR ಪ್ರಾರಂಭಿಸಿ.", "Keep warm after rescue.", "ರಕ್ಷಿಸಿದ ನಂತರ ಬೆಚ್ಚಗೆ ಇಡಿ.", "Do not enter unsafe water.", "ಅಸುರಕ್ಷಿತ ನೀರಿಗೆ ಹೋಗಬೇಡಿ.");
        add("Poisoning", "ವಿಷ ಸೇವನೆ", "Find what was taken.", "ಏನು ಸೇವಿಸಲಾಗಿದೆ ಎಂದು ತಿಳಿದುಕೊಳ್ಳಿ.", "Call emergency or poison help.", "ತುರ್ತು ಅಥವಾ ವಿಷ ಸಹಾಯಕ್ಕೆ ಕರೆ ಮಾಡಿ.", "Carry the container to hospital.", "ಡಬ್ಬಿ ಅಥವಾ ಪ್ಯಾಕೆಟ್ ಆಸ್ಪತ್ರೆಗೆ ತೆಗೆದುಕೊಂಡು ಹೋಗಿ.", "Keep the person still.", "ವ್ಯಕ್ತಿಯನ್ನು ಶಾಂತವಾಗಿ ಇಡಿ.", "Do not force vomiting.", "ಬಲವಂತವಾಗಿ ವಾಂತಿ ಮಾಡಿಸಬೇಡಿ.");
        add("Heat Stroke", "ಉಷ್ಣಾಘಾತ", "Move to a cool shaded place.", "ತಂಪಾದ ನೆರಳಿನ ಸ್ಥಳಕ್ಕೆ ಕರೆದೊಯ್ಯಿ.", "Cool with wet cloth or fan.", "ಒದ್ದೆ ಬಟ್ಟೆ ಅಥವಾ ಗಾಳಿಯಿಂದ ತಂಪಾಗಿಸಿ.", "Call help if confused or faint.", "ಗೊಂದಲ ಅಥವಾ ಮೂರ್ಛೆ ಇದ್ದರೆ ಸಹಾಯಕ್ಕೆ ಕರೆ ಮಾಡಿ.", "Give sips of water if awake.", "ಎಚ್ಚರದಲ್ಲಿದ್ದರೆ ಸ್ವಲ್ಪ ನೀರು ನೀಡಿ.", "Do not give very cold drinks quickly.", "ತುಂಬಾ ತಣ್ಣೀರು ಬೇಗ ಕೊಡಬೇಡಿ.");
        add("Dog Bite", "ನಾಯಿ ಕಡಿತ", "Wash wound with soap and running water.", "ಸಾಬೂನು ಮತ್ತು ಹರಿಯುವ ನೀರಿನಿಂದ ಗಾಯ ತೊಳೆಯಿರಿ.", "Cover with clean cloth.", "ಸ್ವಚ್ಛ ಬಟ್ಟೆಯಿಂದ ಮುಚ್ಚಿ.", "Visit hospital for rabies advice.", "ರೇಬೀಸ್ ಸಲಹೆಗೆ ಆಸ್ಪತ್ರೆಗೆ ಹೋಗಿ.", "Wash for 15 minutes if possible.", "ಸಾಧ್ಯವಾದರೆ 15 ನಿಮಿಷ ತೊಳೆಯಿರಿ.", "Do not ignore small bites.", "ಚಿಕ್ಕ ಕಡಿತವನ್ನೂ ನಿರ್ಲಕ್ಷಿಸಬೇಡಿ.");
        add("Asthma Attack", "ಆಸ್ತಮಾ ದಾಳಿ", "Help the person sit upright.", "ವ್ಯಕ್ತಿಯನ್ನು ನೇರವಾಗಿ ಕುಳ್ಳಿರಿಸಿ.", "Help use their inhaler.", "ಅವರ ಇನ್ಹೇಲರ್ ಬಳಸಲು ಸಹಾಯ ಮಾಡಿ.", "Call help if breathing does not improve.", "ಉಸಿರಾಟ ಸುಧಾರಿಸದಿದ್ದರೆ ಸಹಾಯಕ್ಕೆ ಕರೆ ಮಾಡಿ.", "Keep calm and loosen tight clothes.", "ಶಾಂತವಾಗಿರಿ, ಬಿಗಿ ಬಟ್ಟೆ ಸಡಿಲಿಸಿ.", "Do not make them lie flat.", "ನೆಟ್ಟಗೆ ಮಲಗಿಸಬೇಡಿ.");
        add("Fainting", "ಮೂರ್ಛೆ", "Lay the person down.", "ವ್ಯಕ್ತಿಯನ್ನು ಮಲಗಿಸಿ.", "Raise legs slightly.", "ಕಾಲುಗಳನ್ನು ಸ್ವಲ್ಪ ಮೇಲಕ್ಕೆ ಎತ್ತಿ.", "Check breathing and loosen tight clothing.", "ಉಸಿರಾಟ ನೋಡಿ, ಬಿಗಿ ಬಟ್ಟೆ ಸಡಿಲಿಸಿ.", "Let fresh air in.", "ತಾಜಾ ಗಾಳಿ ಬರಲು ಬಿಡಿ.", "Do not crowd around the person.", "ವ್ಯಕ್ತಿಯ ಸುತ್ತ ಗುಂಪಾಗಬೇಡಿ.");
        add("Eye Injury", "ಕಣ್ಣು ಗಾಯ", "Ask the person not to rub the eye.", "ಕಣ್ಣು ಒರೆಸಬೇಡಿ ಎಂದು ಹೇಳಿ.", "Rinse with clean water for dust or chemical.", "ಧೂಳು ಅಥವಾ ರಾಸಾಯನಿಕಕ್ಕೆ ಸ್ವಚ್ಛ ನೀರಿನಿಂದ ತೊಳೆಯಿರಿ.", "Cover and go to hospital if pain continues.", "ನೋವು ಮುಂದುವರೆದರೆ ಮುಚ್ಚಿ ಆಸ್ಪತ್ರೆಗೆ ಹೋಗಿ.", "Use clean water only.", "ಸ್ವಚ್ಛ ನೀರು ಮಾತ್ರ ಬಳಸಿ.", "Do not press the eye.", "ಕಣ್ಣಿಗೆ ಒತ್ತಡ ಕೊಡಬೇಡಿ.");
        add("Nosebleed", "ಮೂಗಿನಿಂದ ರಕ್ತ", "Sit upright and lean forward.", "ನೇರವಾಗಿ ಕುಳಿತು ಮುಂದೆ ವಾಲಿ.", "Pinch soft part of nose for 10 minutes.", "ಮೂಗಿನ ಮೃದುವಾದ ಭಾಗವನ್ನು 10 ನಿಮಿಷ ಒತ್ತಿ.", "Seek help if bleeding continues.", "ರಕ್ತಸ್ರಾವ ನಿಲ್ಲದಿದ್ದರೆ ಸಹಾಯ ಪಡೆಯಿರಿ.", "Breathe through mouth.", "ಬಾಯಿಯಿಂದ ಉಸಿರಾಡಿ.", "Do not tilt head backward.", "ತಲೆಯನ್ನು ಹಿಂದೆ ವಾಲಿಸಬೇಡಿ.");
        add("Hypothermia", "ದೇಹ ತಣ್ಣಗಾಗುವುದು", "Move to a warm dry place.", "ಬೆಚ್ಚಗಿನ ಒಣ ಸ್ಥಳಕ್ಕೆ ಕರೆದೊಯ್ಯಿ.", "Remove wet clothing.", "ಒದ್ದೆ ಬಟ್ಟೆ ತೆಗೆಯಿರಿ.", "Warm gradually with blankets.", "ಕಂಬಳಿಯಿಂದ ನಿಧಾನವಾಗಿ ಬೆಚ್ಚಗಾಗಿಸಿ.", "Call help if drowsy or confused.", "ನಿದ್ರೆ ಅಥವಾ ಗೊಂದಲ ಇದ್ದರೆ ಸಹಾಯಕ್ಕೆ ಕರೆ ಮಾಡಿ.", "Do not rub skin hard.", "ಚರ್ಮವನ್ನು ಬಲವಾಗಿ ಒರೆಸಬೇಡಿ.");
        add("Allergic Reaction", "ಅಲರ್ಜಿಯ ಪ್ರತಿಕ್ರಿಯೆ", "Look for swelling, rash, or breathing trouble.", "ಊತ, ಚರ್ಮದ ಚುಕ್ಕೆ, ಉಸಿರಾಟ ತೊಂದರೆ ನೋಡಿ.", "Use prescribed auto-injector if available.", "ನಿರ್ದೇಶಿತ ಆಟೋ-ಇಂಜೆಕ್ಟರ್ ಇದ್ದರೆ ಬಳಸಿ.", "Call emergency help for breathing trouble.", "ಉಸಿರಾಟ ತೊಂದರೆ ಇದ್ದರೆ ತುರ್ತು ಸಹಾಯಕ್ಕೆ ಕರೆ ಮಾಡಿ.", "Keep person sitting comfortably.", "ವ್ಯಕ್ತಿಯನ್ನು ಆರಾಮವಾಗಿ ಕುಳ್ಳಿರಿಸಿ.", "Do not delay if lips or throat swell.", "ತುಟಿ ಅಥವಾ ಗಂಟಲು ಊದಿದರೆ ವಿಳಂಬ ಮಾಡಬೇಡಿ.");
        add("Road Accident", "ರಸ್ತೆ ಅಪಘಾತ", "Make the area safe and call 108.", "ಸ್ಥಳ ಸುರಕ್ಷಿತಗೊಳಿಸಿ 108 ಗೆ ಕರೆ ಮಾಡಿ.", "Do not move the injured person unless unsafe.", "ಅಸುರಕ್ಷಿತವಲ್ಲದಿದ್ದರೆ ಗಾಯಾಳುವನ್ನು ಅಲುಗಾಡಿಸಬೇಡಿ.", "Control bleeding with clean cloth.", "ಸ್ವಚ್ಛ ಬಟ್ಟೆಯಿಂದ ರಕ್ತಸ್ರಾವ ನಿಯಂತ್ರಿಸಿ.", "Keep the person still and warm.", "ವ್ಯಕ್ತಿಯನ್ನು ಅಲುಗಾಡಿಸದೆ ಬೆಚ್ಚಗೆ ಇಡಿ.", "Do not remove helmet unless breathing is blocked.", "ಉಸಿರಾಟ ತಡೆದಿಲ್ಲದಿದ್ದರೆ ಹೆಲ್ಮೆಟ್ ತೆಗೆಯಬೇಡಿ.");
    }

    private void add(String en, String kn, String s1En, String s1Kn, String s2En, String s2Kn, String s3En, String s3Kn, String dosEn, String dosKn, String dontsEn, String dontsKn) {
        Emergency e = new Emergency(en, kn, dosEn, dosKn, dontsEn, dontsKn);
        e.steps.add(new Step(s1En, s1Kn));
        e.steps.add(new Step(s2En, s2Kn));
        e.steps.add(new Step(s3En, s3Kn));
        emergencies.add(e);
    }

    private static class Emergency {
        final String en;
        final String kn;
        final String dosEn;
        final String dosKn;
        final String dontsEn;
        final String dontsKn;
        final List<Step> steps = new ArrayList<>();

        Emergency(String en, String kn, String dosEn, String dosKn, String dontsEn, String dontsKn) {
            this.en = en;
            this.kn = kn;
            this.dosEn = dosEn;
            this.dosKn = dosKn;
            this.dontsEn = dontsEn;
            this.dontsKn = dontsKn;
        }

        String name(boolean kannada) {
            return kannada ? kn : en;
        }

        String dos(boolean kannada) {
            return kannada ? dosKn : dosEn;
        }

        String donts(boolean kannada) {
            return kannada ? dontsKn : dontsEn;
        }
    }

    private static class Step {
        final String en;
        final String kn;

        Step(String en, String kn) {
            this.en = en;
            this.kn = kn;
        }

        String text(boolean kannada) {
            return kannada ? kn : en;
        }
    }
}
