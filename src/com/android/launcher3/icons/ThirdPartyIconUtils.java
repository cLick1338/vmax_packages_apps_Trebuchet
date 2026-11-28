package com.android.launcher3.icons;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.drawable.AdaptiveIconDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.Drawable.ConstantState;
import android.graphics.drawable.DrawableWrapper;

import androidx.annotation.Nullable;

import com.android.launcher3.icons.BaseIconFactory.IconOptions;
import com.android.launcher3.util.ComponentKey;

import com.android.launcher3.icons.calendar.DynamicCalendar;
import com.android.launcher3.icons.clock.CustomClock;
import com.android.launcher3.icons.clock.DynamicClock;
import com.android.launcher3.icons.pack.IconPackManager;
import com.android.launcher3.icons.pack.IconResolver;

public class ThirdPartyIconUtils {
    static Drawable getByKey(Context context, ComponentKey key, int iconDpi,
                             IconResolver.DefaultDrawableProvider fallback) {
        IconResolver resolver = IconPackManager.get(context).resolve(key);
        Drawable icon = resolver == null
                ? null
                : resolver.getIcon(iconDpi, fallback);

        // Icon pack clocks go first.
        if (icon != null && resolver.isClock()) {
            return CustomClock.getClock(context, icon, resolver.clockData());
        }

        // Google Clock goes second, but only if the icon pack does not override it.
        if (icon == null && key.componentName.equals(DynamicClock.DESK_CLOCK)) {
            return DynamicClock.getClock(context, iconDpi);
        }

        // Google Calendar is checked last. Only applied if the icon pack does not override it.
        if (icon == null && key.componentName.getPackageName().equals(DynamicCalendar.CALENDAR)) {
            return DynamicCalendar.load(context, key.componentName, iconDpi);
        }

        return resolver != null && icon != null && !(icon instanceof AdaptiveIconDrawable)
                ? new IconPackDrawable(icon) : icon;
    }

    public static boolean isIconPackDrawable(Drawable drawable) {
        return drawable instanceof IconPackDrawable;
    }

    public static BitmapInfo createIconPackBitmap(BaseIconFactory factory, Drawable icon,
            @Nullable IconOptions options) {
        Drawable artwork = ((IconPackDrawable) icon).getDrawable();
        float scale = factory.getNormalizer().getScale(artwork, null, null, null);
        Bitmap bitmap = factory.createIconBitmap(artwork, scale,
                options == null ? BaseIconFactory.MODE_WITH_SHADOW : options.mGenerationMode);
        BitmapInfo info = options != null && options.mExtractedColor != null
                ? BitmapInfo.of(bitmap, options.mExtractedColor) : factory.createIconBitmap(bitmap);
        return info.withFlags(factory.getBitmapFlagOp(options));
    }

    // Preserve icon pack artwork when generating the launcher bitmap.
    static class IconPackDrawable extends DrawableWrapper {
        IconPackDrawable(Drawable drawable) {
            super(drawable);
        }

        @Override
        public ConstantState getConstantState() {
            Drawable drawable = getDrawable();
            ConstantState state = drawable == null ? null : drawable.getConstantState();
            return state == null ? null : new IconPackDrawableState(state);
        }
    }

    private static class IconPackDrawableState extends ConstantState {
        private final ConstantState mWrapped;

        IconPackDrawableState(ConstantState wrapped) {
            mWrapped = wrapped;
        }

        @Override
        public Drawable newDrawable() {
            return new IconPackDrawable(mWrapped.newDrawable());
        }

        @Override
        public Drawable newDrawable(Resources res) {
            return new IconPackDrawable(mWrapped.newDrawable(res));
        }

        @Override
        public int getChangingConfigurations() {
            return mWrapped.getChangingConfigurations();
        }
    }
}
