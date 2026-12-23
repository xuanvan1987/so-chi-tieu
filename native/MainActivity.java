package com.example.sochitieu;

import android.os.Bundle;
import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
    @Override
    public void onCreate(Bundle savedInstanceState) {
        registerPlugin(SctPlugin.class);
        super.onCreate(savedInstanceState);
    }
}
