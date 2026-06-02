package com.example.fitnessapplication.wear;

import android.content.Context;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.wearable.DataClient;
import com.google.android.gms.wearable.DataItem;
import com.google.android.gms.wearable.PutDataMapRequest;
import com.google.android.gms.wearable.PutDataRequest;
import com.google.android.gms.wearable.Wearable;

public class WearSyncManager {
    private final DataClient dataClient;

    public WearSyncManager(Context context) {
        this.dataClient = Wearable.getDataClient(context);
    }

    public void syncStepData(int totalSteps, int totalPoints) {
        PutDataMapRequest putDataMapReq = PutDataMapRequest.create("/step_data");
        putDataMapReq.getDataMap().putInt("steps", totalSteps);
        putDataMapReq.getDataMap().putInt("points", totalPoints);
        putDataMapReq.getDataMap().putLong("timestamp", System.currentTimeMillis());
        
        PutDataRequest putDataReq = putDataMapReq.asPutDataRequest();
        putDataReq.setUrgent();
        Task<DataItem> dataItemTask = dataClient.putDataItem(putDataReq);
    }
}
