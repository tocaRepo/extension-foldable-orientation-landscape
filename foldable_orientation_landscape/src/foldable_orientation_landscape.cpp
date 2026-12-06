#include <dmsdk/sdk.h>

#if defined(DM_PLATFORM_ANDROID)
#include <dmsdk/dlib/android.h>

static void UpdateAndroidOrientation(const char* method_name)
{
    dmAndroid::ThreadAttacher thread;
    JNIEnv* env = thread.GetEnv();
    ANativeActivity* activity = thread.GetActivity();
    if (!env || !activity)
        return;

    jclass controller = dmAndroid::LoadClass(env, activity->clazz, "com.tocarepo.foldableorientationlandscape.AndroidOrientation");
    if (controller && !env->ExceptionCheck())
    {
        jmethodID method = env->GetStaticMethodID(controller, method_name, "(Landroid/app/Activity;)V");
        if (method)
            env->CallStaticVoidMethod(controller, method, activity->clazz);
    }
    if (controller)
        env->DeleteLocalRef(controller);
    if (env->ExceptionCheck())
    {
        env->ExceptionDescribe();
        env->ExceptionClear();
        dmLogWarning("Foldable orientation landscape: Android orientation call failed");
    }
}

#endif

static dmExtension::Result AppInitialize(dmExtension::AppParams*)
{
#if defined(DM_PLATFORM_ANDROID)
    UpdateAndroidOrientation("attach");
#endif
    return dmExtension::RESULT_OK;
}

static dmExtension::Result AppFinalize(dmExtension::AppParams*)
{
#if defined(DM_PLATFORM_ANDROID)
    UpdateAndroidOrientation("detach");
#endif
    return dmExtension::RESULT_OK;
}

static void OnEvent(dmExtension::Params*, const dmExtension::Event* event)
{
#if defined(DM_PLATFORM_ANDROID)
    if (event->m_Event == dmExtension::EVENT_ID_ACTIVATEAPP)
        UpdateAndroidOrientation("attach");
#else
    (void)event;
#endif
}

DM_DECLARE_EXTENSION(FoldableOrientationLandscape, "FoldableOrientationLandscape", AppInitialize, AppFinalize, 0, 0, OnEvent, 0)
