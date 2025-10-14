package com.example.myapplication;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.location.GnssStatus;
import android.os.Bundle;
import android.util.AttributeSet;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class GnssMapView extends View {
	private GnssStatus gnssStatus = null;
	private int r;
	private int height, width;
	private Paint paint = new Paint();
	private int mStrokeColor;
	private boolean filterSatellites = false;
	private int constellationFilter = 0; // 0 for all

	public GnssMapView(Context context, @Nullable AttributeSet attrs) {
		super(context, attrs);
		TypedArray a = context.getTheme().obtainStyledAttributes(
				attrs,
				R.styleable.GnssMapView,
				0, 0);

		try {
			mStrokeColor = a.getColor(R.styleable.GnssMapView_strokeColor, Color.BLUE);
		} finally {
			a.recycle();
		}
	}

	public void setFilterSatellites(boolean filter) {
		this.filterSatellites = filter;
		postInvalidate();
	}

	public void setConstellationFilter(int constellationFilter) {
		this.constellationFilter = constellationFilter;
		postInvalidate();
	}

	@Override
	protected void onSizeChanged(int w, int h, int oldw, int oldh) {
		super.onSizeChanged(w, h, oldw, oldh);
		width = w;
		height = h;
		if (width < height) {
			r = (int) (width / 2 * 0.9);
		} else {
			r = (int) (height / 2 * 0.9);
		}
	}

	public void newStatus(GnssStatus gnssStatus) {
		this.gnssStatus = gnssStatus;
		postInvalidate();
	}

	private int computeXc(double x) {
		return (int) (x + width / 2);
	}

	private int computeYc(double y) {
		return (int) (-y + height / 2);
	}

	@Override
	protected void onDraw(@NonNull Canvas canvas) {
		super.onDraw(canvas);

		paint.setStyle(Paint.Style.STROKE);
		paint.setStrokeWidth(5);
		paint.setColor(mStrokeColor);

		int radius = r;
		canvas.drawCircle(computeXc(0), computeYc(0), radius, paint);
		radius = (int) (radius * Math.cos(Math.toRadians(45)));
		canvas.drawCircle(computeXc(0), computeYc(0), radius, paint);
		radius = (int) (radius * Math.cos(Math.toRadians(60)));
		canvas.drawCircle(computeXc(0), computeYc(0), radius, paint);

		canvas.drawLine(computeXc(0), computeYc(-r), computeXc(0), computeYc(r), paint);
		canvas.drawLine(computeXc(-r), computeYc(0), computeXc(r), computeYc(0), paint);

		paint.setStyle(Paint.Style.FILL);

		if (gnssStatus != null) {
			for (int i = 0; i < gnssStatus.getSatelliteCount(); i++) {
				if (filterSatellites && !gnssStatus.usedInFix(i)) {
					continue;
				}
				int constellation = gnssStatus.getConstellationType(i);
				if (constellationFilter != 0 && constellation != constellationFilter) {
					continue;
				}
				switch (constellation) {
					case GnssStatus.CONSTELLATION_GPS:
						paint.setColor(Color.BLUE);
						break;
					case GnssStatus.CONSTELLATION_GLONASS:
						paint.setColor(Color.RED);
						break;
					case GnssStatus.CONSTELLATION_BEIDOU:
						paint.setColor(Color.GREEN);
						break;
					case GnssStatus.CONSTELLATION_GALILEO:
						paint.setColor(Color.YELLOW);
						break;
					default:
						paint.setColor(Color.GRAY);
						break;
				}

				float az = gnssStatus.getAzimuthDegrees(i);
				float el = gnssStatus.getElevationDegrees(i);
				float x = (float) (r * Math.cos(Math.toRadians(el)) * Math.sin(Math.toRadians(az)));
				float y = (float) (r * Math.cos(Math.toRadians(el)) * Math.cos(Math.toRadians(az)));
				canvas.drawCircle(computeXc(x), computeYc(y), 10, paint);
				paint.setTextAlign(Paint.Align.LEFT);
				paint.setTextSize(30);
				String satID = gnssStatus.getSvid(i) + (gnssStatus.usedInFix(i) ? "(FIX)" : "");
				canvas.drawText(satID, computeXc(x) + 10, computeYc(y) + 10, paint);
			}
		}
	}
}
