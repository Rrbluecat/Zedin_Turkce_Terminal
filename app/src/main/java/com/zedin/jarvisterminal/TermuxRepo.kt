package com.zedin.jarvisterminal

import java.util.Locale

class TermuxRepo {

    // 1. SANAL HAFIZA KATMANI (Performans için HashSet kullandık, arama hızı anlıktır)
    val yukluPaketler = HashSet<String>()
    private var depoGuncelMi = false

    // Orijinal paket havuzun (Aynen korundu)
    private val tumPaketler = listOf(
        "0ad", "0ad-data", "0verkill", "1oom", "2048-c", "2bwm", "2ping", "3dstool", "64tass", "6tunnel",
        "7zip", "8086tiny", "a52dec", "aalib", "aalib-static", "aapt", "aapt2", "abduco", "abiword", 
        "abiword-static", "abook", "abootimg", "abseil-cpp", "abuse", "abuse-frabs", "accessibility-inspector", 
        "ack-grep", "aconv", "acr", "ada", "adms", "adwaita-icon-theme", "adwaita-icon-theme-legacy", "aerc", 
        "afio", "afrog", "agate", "age", "agg", "aha", "aichat", "aidl", "alacritty", "alass", "alembic", 
        "algernon", "alligator", "alpine", "alsa-lib", "alsa-plugins", "alsa-utils", "alsa-utils-static", 
        "amber", "amberol", "amfora", "analitza", "android-tools", "anewer", "angband", "angelfish", 
        "angle-android", "angle-grinder", "ani-cli", "ansifilter", "ansiweather", "ant", "antibody", 
        "antiword", "aom-tools", "aosp-libs", "aosp-utils", "apache-orc", "apache2", "apkeditor", "apkeep", 
        "apksigner", "appstream", "appstream-glib", "apr", "apr-static", "apr-util", "apr-util-static", 
        "apt", "apt-file", "apt-ftparchive", "apt-show-versions", "apt-transport-tor", "aptitude", "aptly", 
        "arc-gtk-theme", "archisteamfarm", "ardentryst", "ardour", "ardour-data", "argon2", "argon2-static", 
        "argp", "argp-static", "aria2", "arianna", "arj", "ark", "arp-scan", "arpack-ng", "arqiver", 
        "artalk", "artikulate", "arturo", "ascii", "asciidoc", "asciidoctor", "asciinema", "asm-lsp", 
        "aspell", "aspell-de", "aspell-en", "aspell-es", "aspell-fr", "aspell-static", "aspnetcore-runtime-10.0", 
        "aspnetcore-runtime-8.0", "aspnetcore-runtime-9.0", "assimp", "astrometry.net", "asymptote", "at", 
        "aterm", "atk", "atomicparsley", "atomvm", "atool", "atril", "attr", "atuin", "aubio", "audacious", 
        "audacity", "audiofile", "audiotube", "authbind", "autoconf", "autojump", "automake", "autossh", 
        "avahi", "aview", "avra", "avrdude", "await", "awesome", "awscli", "axel", "azpainter", "b3sum", 
        "babl", "bash", "bash-completion", "bastet", "bat", "bazel", "bc", "bcal", "bchunk", "bear", "bed", 
        "beets", "below", "bfm", "bftpd", "bgrep", "biboumi", "binaryen", "bindfs", "binutils", "binwalk", 
        "biome", "bison", "bitcoin", "bitlbee", "bitmagnet", "blackbox", "blas-openblas", "blender", "blink", 
        "blinken", "bmon", "bochs", "boinc", "boinctui", "boost", "bore", "borgbackup", "bosh", "botan3", 
        "box2d", "boxedwine", "boxes", "brainfuck", "breeze", "brogue", "brook", "broot", "brotli", "browsh", 
        "bsd-finger", "bsd-games", "bsdtar", "bspwm", "btfs2", "btop", "btrfs-progs", "bubblewrap", "buf", 
        "build-essential", "busybox", "bvi", "byacc", "byobu", "bzip2", "c-ares", "ca-certificates", "cabextract", 
        "cadaver", "caddy", "cairo", "caja", "calc", "calcurse", "calligra", "capnproto", "capstone", "carapace", 
        "carbonyl", "cargo-c", "catdoc", "catgirl", "catimg", "cava", "cbonsai", "cc65", "ccache", "ccextractor", 
        "ccls", "ccrypt", "cdk", "cdrtools", "celluloid", "cfengine", "cfitsio", "cfm", "cgal", "cgdb", "chafa", 
        "check", "cherrytree", "chezmoi", "chicken", "chntpw", "chocolate-doom", "choose", "chromium", "chrony", 
        "cicada", "cinnamon", "ciso", "cjs", "cjson", "ckermit", "clamav", "clang", "clblast", "clifm", "clinfo", 
        "cloudflared", "clpeak", "clucene", "clutter", "cmake", "cmark", "cmatrix", "cmocka", "cmus", "code-oss", 
        "code-server", "codeblocks", "codecrypt", "codelldb", "codesnap", "codon", "cogl", "coinor-cbc", "cointop", 
        "colm", "colordiff", "composer", "containerd", "coreutils", "corgi", "corkscrew", "cowsay", "cpio", 
        "cppcheck", "cpufetch", "cpulimit", "crawl", "croc", "cronie", "crow-translate", "crunch", "cryptopp", 
        "cryptsetup", "crystal", "cscope", "csol", "csview", "ctags", "cuetools", "cups", "curl", "curlie", 
        "cvs", "d8", "daemonize", "dar", "darkhttpd", "darktable", "dart", "dasel", "dash", "dasm", "datamash", 
        "dateutils", "db", "dbus", "dcfldd", "dcmtk", "dconf", "dcraw", "ddrescue", "deadbeef", "debianutils", 
        "debootstrap", "delve", "deno", "desed", "detchar", "deutex", "devilspie", "dex2jar", "dia", "dialog", 
        "dictd", "diff-so-fancy", "diffstat", "difftastic", "diffutils", "dillo", "dirb", "direnv", "discordo", 
        "discount", "diskus", "distant", "distcc", "djvulibre", "dlib", "dmagnetic", "dmenu", "dnglab", "dnote", 
        "dns2tcp", "dnscontrol", "dnslookup", "dnsmap", "dnsmasq", "dnstop", "dnsutils", "docbook-xml", "docker", 
        "docker-compose", "docopt", "doge", "dolphin", "dopewars", "dos2unix", "dosbox", "dosbox-x", "dosemu2", 
        "dosfstools", "dotconf", "doxygen", "dpkg", "dpkg-scanpackages", "drawy", "dropbear", "dtach", "dtc", 
        "dte", "dua", "duc", "duckdb", "duf", "dufs", "duktape", "dunst", "dust", "dvtm", "dwarves", "dwm", "e16", 
        "e2fsprogs", "ebook-tools", "ecj", "ecl", "ed", "edbrowse", "edex-ui", "editorconfig-core-c", "eigen", 
        "eja", "electron", "elfutils", "elinks", "elisa", "elixir", "elvish", "emacs", "emany-plugins", "embree", 
        "emojify", "emscripten", "encfs", "enchant", "engrampa", "enscript", "entr", "eog", "eom", "epiphany", 
        "erlang", "erofs-utils", "esbuild", "espeak", "ethtool", "evince", "eww", "exatorrent", "exercism", 
        "exfatprogs", "exiv2", "exo", "expect", "eza", "faad2", "fakepkg", "fakeroot", "falkon", "far2l", "fasd", 
        "fastfetch", "fastmod", "fatsort", "faust", "fcgi", "fcitx5", "fclones", "fcp", "fd", "fdisk", "fdkaac", 
        "fdm", "fdroidcl", "fdupes", "featherpad", "feh", "fennel", "feroxbuster", "fetchmail", "fff", "ffmpeg", 
        "ffplay", "ffsend", "fftw", "figlet", "file", "filebrowser", "filelight", "finch", "findomain", "findutils", 
        "fio", "firefox", "fish", "flac", "flacon", "flameshot", "flang", "flatbuffers", "flex", "flint", "flow", 
        "fltk", "fluidsynth", "fluxbox", "flyctl", "fmt", "fontconfig", "fontforge-gtk", "foot", "forgejo", 
        "fortune", "fossil", "foundry", "freeglut", "freeimage", "freerdp", "freetype", "fribidi", "frida", 
        "fritzing", "frotz", "frp", "fscan", "fselect", "fsmon", "fvwm", "fwknop", "fx", "fzf", "fzy", "galculator", 
        "game-music-emu", "gap", "garage", "garcon", "gatling", "gauche", "gawk", "gbt", "gcab", "gcal", "gcc-14", 
        "gdb", "gdbm", "gdbserver", "gdk-pixbuf", "gdrive-downloader", "gdu", "geany", "geckodriver", "gecode", 
        "gedit", "gegl", "genext2fs", "gengetopt", "geoclue", "getconf", "geth", "gettext", "gexiv2", "gflags", 
        "gforth", "gh", "ghc", "ghex", "ghostscript", "ghostwriter", "giflib", "gifsicle", "gifski", "gigolo", 
        "gimp", "git", "git-crypt", "git-delta", "git-lfs", "gitea", "gitui", "gkermit", "glab-cli", "glade", 
        "gleam", "glew", "glfw", "glib", "glib-bin", "glow", "glpk", "glslang", "glu", "gmic", "gn", "gnome-calculator", 
        "gnome-terminal", "gnucash", "gnuchess", "gnucobol", "gnugo", "gnuit", "gnumeric", "gnupg", "gnuplot", 
        "gnushogi", "gnutls", "go-musicfox", "goaccess", "goat", "gobang", "gocryptfs", "godot", "goffice", "gogs", 
        "gojq", "golang", "gomuks", "googletest", "goose", "gopass", "gopher", "gopls", "gost", "gotify", "gotop", 
        "gotorrent", "gotty", "gpac", "gperf", "gpgme", "gpgv", "gpicview", "gping", "gpsbabel", "gptfdisk", 
        "gradle", "grafana", "graphicsmagick", "graphviz", "greed", "grep", "grex", "groff", "gron", "groonga", 
        "groovy", "grpcurl", "gsasl", "gsl", "gsound", "gspell", "gstreamer", "gtk2", "gtk3", "gtk4", "gtkwave", 
        "gtt", "gtypist", "gucharmap", "guile", "gum", "gumbo-parser", "gvfs", "gwenview", "gzip", "handbrake", 
        "hangover", "haproxy", "hare", "harfbuzz", "hashdeep", "hcl", "hdparm", "helix", "help2man", "herbstluftwm", 
        "hexcurse", "hexedit", "hexer", "hexyl", "hfsutils", "hidapi", "hilbish", "hledger", "hnterm", "hollywood", 
        "hors", "hping3", "hstr", "html2text", "htop", "htslib", "httping", "httrack", "hub", "hugin", "hugo", 
        "hunspell", "hurl", "hwinfo", "hydroxide", "hyperfine", "i2c-tools", "i2pd", "i3", "i3status", "iamb", 
        "iat", "ibus", "icecast", "icewm", "iconv", "icoutils", "id3v2", "imagemagick", "imath", "imlib2", "indent", 
        "inetutils", "influxdb", "inkscape", "innoextract", "inotify-tools", "intermodal", "inxi", "iodine", 
        "ipcalc", "iperf3", "ipmitool", "iproute2", "ipset", "iptables", "ipv6calc", "irssi", "isync", "itstool", 
        "iverilog", "iw", "jack2", "jackett", "jadx", "janet", "jbig2dec", "jhead", "jless", "jo", "joe", "jove", 
        "jp2a", "jpegoptim", "jq", "jql", "json-c", "jsoncpp", "juice-shop", "jujutsu", "jump", "just", "jwm", 
        "jython", "k2pdfopt", "k9s", "kakoune", "kalgebra", "kalzium", "kanagram", "kate", "kbd", "kcalc", 
        "kdeconnect", "kdenlive", "keepassxc", "kew", "keybase", "keychain", "kibi", "kid3", "kig", "kigo", 
        "kinfocenter", "kitty", "kiwix-tools", "kolourpaint", "konqueror", "konsole", "kotlin", "kpat", "kubectl", 
        "kubo", "kvantum", "kwave", "kwin-x11", "labwc", "lame", "lastpass-cli", "lazygit", "lazyjj", "ldc", 
        "ldd", "ldns", "leanify", "ledger", "lego", "lensfun", "leptonica", "less", "lesspipe", "leveldb", "lf", 
        "lftp", "lgogdownloader", "lhasa", "libarchive", "libarrow-cpp", "libass", "libblkid", "libbluray", 
        "libbsd", "libcap", "libcurl", "libdb", "libdrm", "libevent", "libffi", "libflac", "libfuse3", "libgcrypt", 
        "libgit2", "glib", "libgmp", "libgnutls", "libgpg-error", "libice", "libiconv", "libicu", "libjpeg-turbo", 
        "libjxl", "libllvm", "liblzma", "libmpfr", "libnotify", "libogg", "libopus", "libpcap", "libpng", 
        "libprotobuf", "librsvg", "libseccomp", "libsodium", "libsoxr", "libspatialite", "libspdlog", "libsqlite", 
        "libssh2", "libtalloc", "libtasn1", "libtheora", "libtiff", "libtool", "libtorrent-rasterbar", "libunbound", 
        "libunistring", "libusb", "libuv", "libv4l", "libvpx", "libwavpack", "libwayland", "libwebp", "libwebsockets", 
        "libwolfssl", "libx11", "libx264", "libx265", "libxcb", "libxml2", "libxslt", "libyaml", "libzmq", "libzstd", 
        "lierolibre", "lighttpd", "lilv", "lilypond", "links", "lite-xl", "llama-cpp", "lld", "lldb", "llvm", 
        "lnav", "lnd", "logo-ls", "logrotate", "loksh", "love", "lowdown", "lrzip", "lrzsz", "lsd", "lsix", "lsof", 
        "ltrace", "lua54", "luajit", "luarocks", "luanti", "lux", "lvm2", "lxappearance", "lxc", "lxqt", "lxtask", 
        "lxterminal", "lychee", "lynx", "lyx", "lz4", "lzip", "lzop", "m4", "macchanger", "macchina", "magic-wormhole-rs", 
        "mailutils", "make", "mandoc", "mangal", "mangohud", "manpages", "mariadb", "marksman", "matchbox-keyboard", 
        "mate-desktop", "mate-terminal", "mathomatic", "matplotlib", "matterbridge", "maxima", "mbedtls", "mc", 
        "mcfly", "md4c", "mdbook", "mdbtools", "mdns-scan", "mdp", "mediainfo", "mediamtx", "megacmd", "megatools", 
        "meld", "memcached", "mercury", "mesa", "mfcuk", "mg", "mgba", "micro", "microsocks", "milkytracker", 
        "miller", "minicom", "minidlna", "miniflux", "minikube", "minimodem", "miniserve", "minisign", "miniupnpc", 
        "minizinc", "mint-themes", "mixxx", "mkbootimg", "mkp224o", "mksh", "mktorrent", "mkvtoolnix", "mlocate", 
        "mlt", "moarvm", "mold", "monero", "mongodb", "mono", "monolith", "moon-buggy", "moreutils", "mosh", 
        "mosquitto", "most", "mousepad", "movit", "mp3gain", "mp3splt", "mpc", "mpd", "mpg123", "mplayer", "mpv", 
        "mruby", "msmtp", "mtd-utils", "mtools", "mtpaint", "mtr", "mu", "muffin", "mujs", "multitail", "mupdf", 
        "musescore", "mutt", "mutter", "mympd", "n2n", "nala", "nali", "nano", "nasm", "natpmpc", "navi", 
        "navidrome", "ncdc", "ncdu", "ncftp", "ncmpcpp", "ncpamixer", "ncspot", "ncurses", "ncurses-utils", 
        "ndk-sysroot", "neochat", "neofetch", "neomutt", "neovim", "nerdfix", "net-snmp", "net-tools", 
        "netcat-openbsd", "netcdf-c", "nethack", "nethogs", "netpbm", "netsurf", "newsboat", "nextcloud-client", 
        "nexttrace", "nfs-utils", "nginx", "ngircd", "ngspice", "nim", "ninja", "ninvaders", "nlohmann-json", 
        "nlopt", "nmap", "nmh", "nmon", "nnn", "no-more-secrets", "nodejs", "notcurses", "notmuch", "npm", 
        "nsis", "nsnake", "nstool", "ntfs-3g", "nudoku", "nushell", "nwipe", "nxengine", "nyancat", "nzbget", 
        "oathtool", "ocl-icd", "ocrad", "octave", "odt2txt", "oh-my-posh", "ollama", "onefetch", "oneko-sakura", 
        "oniguruma", "onnxruntime", "open-adventure", "openal-soft", "openbabel", "openblas", "openbox", 
        "opencv", "openexr", "opengl", "openh264", "openjdk-17", "openjdk-21", "openjpeg", "openldap", "openmpi", 
        "opensc", "openscad", "openssh", "openssl", "opensubdiv", "openttd", "openvdb", "openvpn", "openxr", 
        "optipng", "opus-tools", "orca", "osm2pgsql", "osmium-tool", "osslsigncode", "ovmf", "oxipng", "oxlint", 
        "oxygen", "p11-kit", "p7zip", "pacman", "pacman-contrib", "palapeli", "panda3d", "pandoc", "pango", 
        "paperkey", "par2", "parallel", "pari", "parole", "parted", "pass", "passage", "pastebinit", "pastel", 
        "patch", "patchelf", "patchutils", "pathpicker", "pavucontrol", "payload-dumper-go", "pciutils", 
        "pcmanfm", "pcmanfm-qt", "pcre2", "pcscd", "pcsx-rearmed", "pdf2svg", "pdfcpu", "pdfgrep", "pdftk", 
        "peaclock", "peco", "perl", "php", "php-fpm", "phpmyadmin", "pianobar", "pick", "picocom", "picolisp", 
        "picom", "pidgin", "pigz", "pinentry", "pingme", "pipes-sh", "pipewire", "pixiewps", "pixz", "pkg-config", 
        "pkgfile", "pkgtop", "plantuml", "plasma-desktop", "plasma-workspace", "plotutils", "pluma", "plutovg", 
        "pngcrush", "pngquant", "pocketbase", "poke", "polipo", "polybar", "polyphone", "poppler", "portaudio", 
        "portmidi", "postgresql", "potrace", "povray", "powerdevil", "praat", "privoxy", "procps", "procs", 
        "profanity", "progress", "proj", "proot", "proot-distro", "protobuf", "proton-bridge", "proxmark3", 
        "proxychains-ng", "psmisc", "ptunnel-ng", "pueue", "pulseaudio", "pup", "pure-ftpd", "putty", "pv", 
        "pwgen", "pwsafe", "pybind11", "pycairo", "pygobject", "pyqt5", "pyside6", "python", "python-pip", 
        "python-numpy", "python-scipy", "python-torch", "python-yt-dlp", "qalc", "qb64", "qbe", "qbittorrent", 
        "qemu-system-x86-64", "qemu-user-aarch64", "qemu-utils", "qgit", "qpdf", "qscintilla", "qt-creator", 
        "qt5-qtbase", "qt6-qtbase", "qt6ct", "qterminal", "qtkeychain", "quazip", "quickjs-ng", "quilt", 
        "r-base", "rabbitmq-server", "racket", "radare2", "rage", "ragel", "railway-cli", "ranger", "rapidjson", 
        "ratpoison", "rav1e", "rawtherapee", "raylib", "rbw", "rc", "rclone", "rcm", "rcs", "rdfind", "rdiff", 
        "re2c", "readline", "realesrgan-ncnn-vulkan", "recode", "recoll", "recordmydesktop", "recutils", "redir", 
        "redis", "redland", "remind", "reptyr", "restic", "rgbds", "rhash", "rhythmbox", "rig", "rinetd", "ripgrep", 
        "ripgrep-all", "rizin", "rlwrap", "rofi", "roxterm", "rpm", "rq", "rsync", "rtmpdump", "rtorrent", 
        "rubberband", "rubiks-cube", "ruby", "rucola", "ruff", "ruffle", "runc", "runit", "rush", "rust", 
        "rust-analyzer", "rustscan", "rxfetch", "s-nail", "sabnzbd", "samba", "samurai", "sassc", "sc-im", 
        "scala", "scc", "sccache", "scdoc", "schismtracker", "scite", "scrcpy", "screen", "screenfetch", 
        "scrot", "sd", "sdcv", "sdl2", "sdl3", "sdlpal", "seafile-client", "seanime", "secure-delete", "sed", 
        "sendme", "senpai", "sensible-utils", "sfeed", "sfml", "sftpgo", "shaderc", "shared-mime-info", "shark", 
        "sharutils", "shc", "sheldon", "shell2http", "shellcheck", "shellharden", "shellinabox", "shfmt", 
        "shiori", "shntool", "shotcut", "signify", "silicon", "silversearcher-ag", "simde", "simdjson", "simh", 
        "simulide", "sing-box", "skate", "sl", "slang", "sleuthkit", "slides", "slugify", "smartmontools", 
        "snapcast-server", "snowflake", "socat", "softether-vpn", "soju", "solana", "solidity", "songrec", 
        "sops", "sox", "spectacle", "speechd", "speedtest-go", "speex-utils", "spek", "spglib", "spidermonkey", 
        "spiped", "spirv-tools", "spotify-qt", "sqlcipher", "sqlite", "squashfs-tools-ng", "squashfuse", 
        "squid", "srt-tools", "ssdb", "ssdeep", "sshfs", "sshpass", "sshping", "sslscan", "sssnake", "ssss", 
        "st", "starship", "startup-notification", "stash", "stb", "stdman", "steghide", "stern", "stockfish", 
        "stoken", "stone", "stow", "strace", "streamripper", "sttr", "stunnel", "stylua", "subversion", "sudo", 
        "suite3270", "suitesparse", "sun", "supercollider", "superfile", "supertuxkart", "surf", "surfraw", 
        "surreal", "svt-av1", "swaks", "sway", "swi-prolog", "swig", "swtpm", "sxhkd", "syncthing", "systemsettings", 
        "tabbed", "tabby", "tageditor", "taglib", "taplo", "tar", "task-spooler", "taskwarrior", "tcc", "tcl", 
        "tcpdump", "tcplay-veracrypt", "tcsh", "tdb-tools", "tea", "tealdeer", "tectonic", "telegram-desktop", 
        "teleport-tsh", "television", "tenacity", "tere", "termimage", "termshark", "termux-am", "termux-api", 
        "termux-apt-repo", "termux-auth", "termux-elf-cleaner", "termux-exec", "termux-gui-package", "termux-keyring", 
        "termux-licenses", "termux-services", "termux-tools", "termux-x11-nightly", "teseq", "tesseract", 
        "testdisk", "testssl-sh", "texinfo", "texlab", "texlive-installer", "texstudio", "texworks", "tgpt", 
        "thc-hydra", "the-powder-toy", "thrift", "thunar", "thunderbird", "tidy", "tig", "tigervnc", "tilda", 
        "tilde", "tilix", "time", "timewarrior", "timg", "timidity++", "tinc", "tint2", "tintin++", "tinyemu", 
        "tinyproxy", "tinysparql", "tk", "tmate", "tmux", "toilet", "tokei", "tokodon", "topgrade", "tor", 
        "torsocks", "toxic", "tracepath", "traceroute", "translate-shell", "transmission-gtk", "tree", "tree-sitter", 
        "trigger-rally", "trojan-go", "trunk", "trurl", "trzsz-go", "tshark", "tsocks", "tsu", "ttf-dejavu", 
        "ttf-jetbrains-mono", "ttf-nerd-fonts-symbols", "tty-clock", "tty-solitaire", "ttyd", "ttyper", "ttyplot", 
        "ttyrec", "tumbler", "tur-repo", "turbo", "tut", "tuxpaint", "tvheadend", "tweego", "twolame", "txikijs", 
        "typioca", "typst", "uchardet", "udftools", "udocker", "uftrace", "uget", "ugrep", "unar", "unbound", 
        "unicorn", "unifdef", "units", "unixodbc", "unpaper", "unrar", "unshield", "unzip", "up", "upower", 
        "upx", "urdfdom", "usbmuxd", "usbutils", "usd", "usql", "utf8proc", "uthash", "util-linux", "uutils-coreutils", 
        "uv", "uwsgi", "v2ray", "v4l-utils", "valac", "valkey", "vamp-plugin-sdk", "vapoursynth", "vbindiff", 
        "vcsh", "vde2", "ved", "vegeta", "vgmstream", "vhs", "viddy", "video-downloader", "vifm", "vile", "vim", 
        "vim-gtk", "virglrenderer", "virustotal-cli", "vis", "vitetris", "viu", "vivid", "vkmark", "vlan", "vlc", 
        "vnstat", "vobsub2srt", "vomit", "vorbis-tools", "vtm", "vttest", "vulkan-headers", "vulkan-loader", 
        "vulkan-tools", "vulkan-validation-layers", "w3m", "wabt", "wakatime-cli", "walk", "wallust", "warmux", 
        "wasmer", "wasmtime", "watchexec", "wavemon", "wavpack", "waypipe", "wayvnc", "wcalc", "wcslib", "wdiff", 
        "webkit2gtk-4.1", "websocat", "websocketd", "weechat", "weggli", "wego", "weston", "wezterm", "wget", 
        "wget2", "wgetpaste", "which", "whiptail", "whitebox-tools", "whois", "wiggle", "wimlib", "wine-stable", 
        "winetricks", "wireguard-tools", "wireproxy", "wireshark-qt", "wiz", "wlr-randr", "wlroots", "wmaker", 
        "wmctrl", "woff2", "wol", "wordgrinder", "wpa-supplicant", "wren", "wrk", "wtfutil", "wush", "wuzz", 
        "wxmaxima", "wxwidgets", "x11-repo", "x11vnc", "x264", "x265", "x2x", "xapian-tools", "xapp", "xarchiver", 
        "xbill", "xboard", "xcape", "xcb-proto", "xcb-util", "xclip", "xcompmgr", "xdelta3", "xdg-desktop-portal", 
        "xdg-user-dirs", "xdg-utils", "xdotool", "xerces-c", "xeyes", "xfce4", "xfce4-panel", "xfce4-terminal", 
        "xfconf", "xfdashboard", "xfdesktop", "xfwm4", "xh", "xkeyboard-config", "xmake", "xmlsec", "xmlstarlet", 
        "xmlto", "xmoto", "xorg-server", "xorg-xauth", "xorg-xcalc", "xorg-xclock", "xorg-xkbcomp", "xorgproto", 
        "xorriso", "xournalpp", "xpdf", "xpenguins", "xrdp", "xsel", "xsettingsd", "xsltproc", "xvidcore", 
        "xvkbd", "xwallpaper", "xwayland", "xxd", "xxhash", "xz-utils", "yad", "yadm", "yajl", "yara", "yarn", 
        "yasm", "yazi", "yoga", "yosys", "youtubedr", "yq", "yt-dlp", "ytfzf", "ytui-music", "z3", "zaz", "zbar", 
        "zeal", "zellij", "zen-browser", "zenity", "zeronet", "zerotier-one", "zip", "zk", "zlib", "zmap", "znc", 
        "zola", "zopfli", "zoxide", "zpaq", "zphisher", "zrok", "zsh", "zsh-completions", "zssh", "zstd", 
        "zsync", "zziplib", "zzuf"
    )

    // Akıllı Paket Arama Fonksiyonu (pkg search muadili)
    fun paketAra(sorgu: String): String {
        if (sorgu.isEmpty()) return "[HATA] Lütfen aranacak kelimeyi girin. Örn: paket_ara python"

        val temizSorgu = sorgu.lowercase(Locale.ROOT)
        val bulunanlar = tumPaketler.filter { it.contains(temizSorgu) }

        if (bulunanlar.isEmpty()) {
            return "\nSorgu ile eşleşen bir paket bulunamadı: '$sorgu'\n"
        }

        val sb = StringBuilder()
        sb.append("\n=== EŞLEŞEN PAKETLER (${bulunanlar.size} Adet) ===\n")
        bulunanlar.forEach { paket ->
            sb.append("  * $paket\n")
        }
        return sb.toString()
    }

    // 2. SANAL GÜNCELLEME MOTORU (apt update simülasyonu)
    fun depoGuncelle(): String {
        depoGuncelMi = true
        return "\nAlınıyor:1 https://packages.zedin.org/termux/core InRelease [124 kB]\n" +
               "Alınıyor:2 https://packages.zedin.org/termux/cyber InRelease [45 kB]\n" +
               "Bağlantı kuruldu. Paket listeleri başarıyla güncellendi!\n"
    }

    // 3. AKILLI VE PERFORMANSLI YÜKLEME MOTORU (apt install simülasyonu)
    fun paketYukle(paketAdi: String): String {
        val temizAd = paketAdi.trim().lowercase(Locale.ROOT)

        if (!depoGuncelMi) {
            return "\n[HATA] Paket listeleri güncel değil! Önce 'apt update' komutunu çalıştırın.\n"
        }

        if (!tumPaketler.contains(temizAd)) {
            return "\n[HATA] '$temizAd' paketi resmi depoda bulunamadı!\n"
        }

        if (yukluPaketler.contains(temizAd)) {
            return "\n[BİLGİ] '$temizAd' zaten en güncel sürümde yüklü.\n"
        }

        val sb = StringBuilder()
        sb.append("\nPaket bağımlılıkları çözümleniyor...\n")

        // === AKILLI TOPLU PAKET / BAĞIMLILIK MOTORU (Rule-Based) ===
        val yuklenecekSeri = mutableListOf<String>()
        
        when (temizAd) {
            "build-essential" -> {
                sb.append("-> Meta-paket tespit edildi! Geliştirici araçları listeye ekleniyor...\n")
                // Alt bağımlılıkları sırayla ekliyoruz
                if (!yukluPaketler.contains("gcc-14")) yuklenecekSeri.add("gcc-14")
                if (!yukluPaketler.contains("make")) yuklenecekSeri.add("make")
                if (!yukluPaketler.contains("binutils")) yuklenecekSeri.add("binutils")
                yuklenecekSeri.add(temizAd)
            }
            "python-numpy" -> {
                sb.append("-> Matematik kütüphanesi için çekirdek Python gereksinimi tespit edildi.\n")
                if (!yukluPaketler.contains("python")) yuklenecekSeri.add("python")
                yuklenecekSeri.add(temizAd)
            }
            "python-scipy", "python-torch" -> {
                sb.append("-> Gelişmiş modül için Python ve Numpy gereksinimleri tespit edildi.\n")
                if (!yukluPaketler.contains("python")) yuklenecekSeri.add("python")
                if (!yukluPaketler.contains("python-numpy")) yuklenecekSeri.add("python-numpy")
                yuklenecekSeri.add(temizAd)
            }
            else -> {
                // Normal tekli paket
                yuklenecekSeri.add(temizAd)
            }
        }

        // Simüle yükleme çıktısı basma ve Hafızaya Kaydetme
        yuklenecekSeri.forEach { paket ->
            sb.append("[$paket] indiriliyor (Simüle boyut: ${ (1..15).random() } MB)... %100\n")
            sb.append("[$paket] kuruluyor ve ayarlanıyor...\n")
            yukluPaketler.add(paket) // Zamandan ve alandan tam tasarruf, O(1) hızında sisteme yazıldı.
        }

        sb.append("\n[BAŞARILI] Kurulum tamamlandı. Sistem kararlı.\n")
        return sb.toString()
    }
}
