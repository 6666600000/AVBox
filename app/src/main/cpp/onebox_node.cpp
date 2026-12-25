#include <jni.h>
#include <node.h>
#include <android/log.h>
#include <pthread.h>
#include <unistd.h>
#include <cstdio>
#include <cstdlib>
#include <cstring>
#include <ctime>
#include <string>
#include <vector>

namespace {

int pipe_stdout[2];
int pipe_stderr[2];

// 包名随通道变化（正式版/dev 共存安装），数据目录按进程名推导，
// 不写死包名。cmdline 形如 <package> 或 <package>:<process>。
const std::string& files_dir() {
    static const std::string dir = [] {
        std::string pkg;
        if (FILE* f = fopen("/proc/self/cmdline", "r")) {
            char buf[256] = {0};
            if (fgets(buf, sizeof(buf), f)) pkg = buf;
            fclose(f);
        }
        auto colon = pkg.find(':');
        if (colon != std::string::npos) pkg.erase(colon);
        if (pkg.empty()) pkg = "com.github.avbox.osc.introskip";
        return "/data/data/" + pkg + "/files/";
    }();
    return dir;
}

void* pump(void* arg) {
    int fd = *static_cast<int*>(arg);
    char buffer[512];
    std::string line;
    ssize_t n;
    while ((n = read(fd, buffer, sizeof(buffer))) > 0) {
        for (ssize_t i = 0; i < n; i++) {
            if (buffer[i] == '\n') {
                __android_log_print(ANDROID_LOG_INFO, "LogVar", "%s", line.c_str());
                if (FILE* flag = fopen((files_dir() + "log-enabled").c_str(), "r")) {
                    fclose(flag);
                    if (FILE* f = fopen((files_dir() + "logvar-node.log").c_str(), "a")) {
                    char ts[32];
                    time_t now = time(nullptr);
                    strftime(ts, sizeof(ts), "%m-%d %H:%M:%S", localtime(&now));
                    fprintf(f, "[%s] %s\n", ts, line.c_str());
                    fclose(f);
                    }
                }
                line.clear();
            } else {
                line += buffer[i];
            }
        }
    }
    if (!line.empty()) {
        __android_log_print(ANDROID_LOG_INFO, "LogVar", "%s", line.c_str());
    }
    return nullptr;
}

void redirect_stdio() {
    setvbuf(stdout, nullptr, _IOLBF, 0);
    setvbuf(stderr, nullptr, _IONBF, 0);
    pipe(pipe_stdout);
    dup2(pipe_stdout[1], STDOUT_FILENO);
    pipe(pipe_stderr);
    dup2(pipe_stderr[1], STDERR_FILENO);
    pthread_t t1;
    pthread_t t2;
    pthread_create(&t1, nullptr, pump, &pipe_stdout[0]);
    pthread_detach(t1);
    pthread_create(&t2, nullptr, pump, &pipe_stderr[0]);
    pthread_detach(t2);
}

}  // namespace

extern "C" JNIEXPORT jint JNICALL
Java_com_github_avbox_osc_danmu_LogVarNode_startNode(JNIEnv* env, jobject thiz, jobjectArray args) {
    redirect_stdio();
    jsize count = env->GetArrayLength(args);
    std::vector<std::string> storage;
    storage.reserve(count);
    for (jsize i = 0; i < count; i++) {
        auto arg = static_cast<jstring>(env->GetObjectArrayElement(args, i));
        const char* chars = env->GetStringUTFChars(arg, nullptr);
        storage.emplace_back(chars == nullptr ? "" : chars);
        if (chars != nullptr) env->ReleaseStringUTFChars(arg, chars);
    }
    std::vector<char*> argv;
    argv.reserve(count);
    for (auto& s : storage) argv.push_back(s.data());
    return node::Start(static_cast<int>(count), argv.data());
}
