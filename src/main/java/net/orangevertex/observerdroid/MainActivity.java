package net.orangevertex.observerdroid;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
    }

    public void sendMessage(View view) {
        Intent intent = new Intent(this, OpenGLES20Activity.class);
//        intent.putExtra(EXTRA_MESSAGE, message);
        startActivity(intent);
    }

}
