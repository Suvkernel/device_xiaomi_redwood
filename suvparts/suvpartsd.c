/*
 * suvpartsd: gives SuvParts a shell for its kernel controls without root.
 *
 * SuvParts runs as a normal privileged app, which cannot write /sys or
 * /proc/sys, flash boot or read the kernel log. init starts this daemon as
 * root in the confined suvpartsd SELinux domain and hands it the
 * /dev/socket/suvparts socket. Every connection from SuvParts gets its own
 * /system/bin/sh with the socket as stdin, stdout and stderr, the same way
 * SuvParts talks to `su` on a rooted phone. What that shell may touch is
 * set by the suvpartsd policy, not by this program.
 *
 * Only the SuvParts app domain (or root) may connect: SELinux enforces it on
 * the socket, and the peer's context is checked again here.
 *
 * SPDX-License-Identifier: Apache-2.0
 */

#define LOG_TAG "suvpartsd"

#include <errno.h>
#include <fcntl.h>
#include <signal.h>
#include <stdlib.h>
#include <string.h>
#include <sys/socket.h>
#include <sys/stat.h>
#include <sys/un.h>
#include <unistd.h>

#include <log/log.h>
#ifndef SUVPARTSD_TEST
#include <cutils/sockets.h>
#include <selinux/selinux.h>
#endif

/* init creates it from "socket suvparts" in suvpartsd.rc */
#define SOCKET_NAME "suvparts"
#define SHELL "/system/bin/sh"
#define SHELL_PATH "/system/bin:/system_ext/bin:/vendor/bin"
/* The only SELinux domain allowed in, whatever MLS categories it carries */
#define APP_CONTEXT_PREFIX "u:r:suvparts_app:"
#define LISTEN_BACKLOG 4

static int peer_allowed(int fd) {
#ifdef SUVPARTSD_TEST
    /* Test build, started by hand on a rooted phone: no SuvParts domain there */
    (void)fd;
    return 1;
#else
    struct ucred cred;
    socklen_t len = sizeof(cred);
    if (getsockopt(fd, SOL_SOCKET, SO_PEERCRED, &cred, &len) < 0) return 0;
    if (cred.uid == 0) return 1;

    char *con = NULL;
    if (getpeercon(fd, &con) < 0) return 0;
    int ok = strncmp(con, APP_CONTEXT_PREFIX, strlen(APP_CONTEXT_PREFIX)) == 0;
    if (!ok) ALOGW("refused uid %d (%s)", cred.uid, con);
    freecon(con);
    return ok;
#endif
}

static void run_shell(int fd) {
    setsid();
    dup2(fd, STDIN_FILENO);
    dup2(fd, STDOUT_FILENO);
    dup2(fd, STDERR_FILENO);
    if (fd > STDERR_FILENO) close(fd);
    umask(077);
    setenv("PATH", SHELL_PATH, 1);
    signal(SIGCHLD, SIG_DFL);
    signal(SIGPIPE, SIG_DFL);
    execl(SHELL, "sh", (char *)NULL);
    _exit(127);
}

#ifdef SUVPARTSD_TEST
/* Test build only: bind a path, since init does not make the socket */
static int bind_path(const char *path) {
    int fd = socket(AF_UNIX, SOCK_STREAM | SOCK_CLOEXEC, 0);
    if (fd < 0) return -1;
    struct sockaddr_un addr = {.sun_family = AF_UNIX};
    strncpy(addr.sun_path, path, sizeof(addr.sun_path) - 1);
    unlink(path);
    if (bind(fd, (struct sockaddr *)&addr, sizeof(addr)) < 0 || chmod(path, 0666) < 0) {
        close(fd);
        return -1;
    }
    return fd;
}
#endif

int main(int argc, char **argv) {
#ifdef SUVPARTSD_TEST
    int fd = argc > 1 ? bind_path(argv[1]) : -1;
#else
    (void)argc;
    (void)argv;
    int fd = android_get_control_socket(SOCKET_NAME);
#endif
    if (fd < 0 || listen(fd, LISTEN_BACKLOG) < 0) {
        ALOGE("no socket: %s", strerror(errno));
        return 1;
    }
    /* Shells exit on their own when SuvParts closes the socket; let the kernel reap them */
    signal(SIGCHLD, SIG_IGN);
    signal(SIGPIPE, SIG_IGN);

    for (;;) {
        int c = accept4(fd, NULL, NULL, SOCK_CLOEXEC);
        if (c < 0) {
            if (errno != EINTR) ALOGW("accept: %s", strerror(errno));
            continue;
        }
        if (!peer_allowed(c)) {
            close(c);
            continue;
        }
        pid_t pid = fork();
        if (pid == 0) {
            close(fd);
            /* dup2 clears CLOEXEC on 0-2; the original fd closes on exec */
            run_shell(c);
        }
        if (pid < 0) ALOGE("fork: %s", strerror(errno));
        close(c);
    }
}
