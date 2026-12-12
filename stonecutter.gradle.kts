stonecutter active "26.2-fabric"

stonecutter parameters {
    replacements {
        // 1.21.11: Mojang adlarında ResourceLocation → Identifier oldu (v0.2'de gerekir)
        string(current.parsed >= "1.21.11") {
            replace("ResourceLocation", "Identifier")
        }
        // 26.1: GuiGraphics → GuiGraphicsExtractor (yöntem farkları compat/ içinde koşullu)
        string(current.parsed >= "26.1") {
            replace("GuiGraphics", "GuiGraphicsExtractor")
        }
    }
}
