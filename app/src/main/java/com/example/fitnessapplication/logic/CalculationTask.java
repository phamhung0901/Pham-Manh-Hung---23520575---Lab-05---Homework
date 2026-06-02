package com.example.fitnessapplication.logic;

import android.os.AsyncTask;

public class CalculationTask extends AsyncTask<Integer, Void, CalculationTask.Result> {

    public interface OnResultListener {
        void onResult(Result result);
    }

    private final OnResultListener listener;

    public CalculationTask(OnResultListener listener) {
        this.listener = listener;
    }

    @Override
    protected Result doInBackground(Integer... steps) {
        int stepCount = steps[0];
        double calories = stepCount * 0.04;
        int points = stepCount / 100;
        return new Result(calories, points);
    }

    @Override
    protected void onPostExecute(Result result) {
        if (listener != null) {
            listener.onResult(result);
        }
    }

    public static class Result {
        public final double calories;
        public final int points;

        public Result(double calories, int points) {
            this.calories = calories;
            this.points = points;
        }
    }
}
