# usage: props.sh <neoform> <neoforge> <neo loader range> <fabric api> <fcap> [fabric loader]
cat >> gradle.properties <<EOP


## Multi-loader

# The vanilla game the common module compiles against (NeoForm, no loader).
neo_form_version=$1
# NeoForge build and the loader range its mods.toml asks for.
neoforge_version=$2
neoforge_loader_version_range=$3
# Fabric build.
fabric_loader_version=${6:-0.16.14}
fabric_version=$4
forge_config_api_port_version=$5
EOP
