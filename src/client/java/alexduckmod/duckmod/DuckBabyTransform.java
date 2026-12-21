package alexduckmod.duckmod;

import java.util.Map.Entry;
import java.util.Set;
import java.util.function.UnaryOperator;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.MeshTransformer;
import net.minecraft.client.model.geom.builders.PartDefinition;

public record DuckBabyTransform(float headYOffset, float headZOffset, float bodyScale, float bodyYOffset, Set<String> headParts) implements MeshTransformer {

    @Override
    public MeshDefinition apply(MeshDefinition mesh) {
        float scale = 1.0F / bodyScale;
        UnaryOperator<PartPose> headTransform = pose -> pose.translated(0.0F, headYOffset, headZOffset);
        UnaryOperator<PartPose> bodyTransform = pose -> pose.translated(0.0F, bodyYOffset, 0.0F).scaled(scale);
        MeshDefinition babyMesh = new MeshDefinition();

        for (Entry<String, PartDefinition> entry : mesh.getRoot().getChildren()) {
            String name = entry.getKey();
            PartDefinition part = entry.getValue();
            babyMesh.getRoot().addOrReplaceChild(name, part.transformed(headParts.contains(name) ? headTransform : bodyTransform));
        }

        return babyMesh;
    }
}