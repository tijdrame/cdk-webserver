package com.emard;

import software.amazon.awscdk.Fn;
import software.amazon.awscdk.services.ec2.*;
import software.amazon.awscdk.services.iam.IRole;
import software.amazon.awscdk.services.iam.Role;
import software.amazon.awscdk.services.ssm.StringParameter;
import software.constructs.Construct;
import software.amazon.awscdk.Stack;
import software.amazon.awscdk.StackProps;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

public class WebserverStack extends Stack {
    public WebserverStack(final Construct scope, final String id) {
        this(scope, id, null);
    }

    public WebserverStack(final Construct scope, final String id, final StackProps props) {
        super(scope, id, props);
        //recuperer les parametres depuis SSM
        final String vpcId = StringParameter.valueFromLookup(this,"/vpc/demoVPCID");
        //Import the iam role demoIAMRoleforEC21926
        IRole importedRole = Role
                .fromRoleArn(this, "IAMRoleImport", Fn.importValue("demoIAMRoleforEC21926"));

        IVpc vpc = Vpc.fromLookup(this, "ImportedVpc", VpcLookupOptions.builder()
                        .vpcId(vpcId)
                .build());
        // Security Group
        SecurityGroup demoSG = SecurityGroup.Builder.create(this, "demoSG")
                .vpc(vpc)
                .securityGroupName("allow http traffic")
                .allowAllOutbound(true)
                .build();
        demoSG.addIngressRule(Peer.anyIpv4(), Port.tcp(80), "allow http traffic");

        // EC2 Instance
        Instance demoEC2 = Instance.Builder.create(this, "demoEC2")
                .vpc(vpc)
                .vpcSubnets(SubnetSelection.builder()
                        .subnetType(SubnetType.PUBLIC)
                        .build())
                .role(importedRole)
                .securityGroup(demoSG)
                .instanceType(InstanceType.of(InstanceClass.T2, InstanceSize.MICRO))
                .machineImage(MachineImage.latestAmazonLinux2())
                /*.machineImage(MachineImage.latestAmazonLinux(
                        AmazonLinuxImageProps.builder()
                                .generation(AmazonLinuxGeneration.AMAZON_LINUX_2)
                                .build()))*/
                //.keyName("demo_udemy")
                .keyPair(KeyPair.fromKeyPairName(this, "KeyPair", "demo_udemy"))
                .build();
        // UserData (si le fichier est dans src/main/resources/userdata.sh)
        try {
            String userData = Files.readString(
                    Paths.get("src/main/resources/userdata.sh"),
                    StandardCharsets.UTF_8
            );
            demoEC2.addUserData(userData);
        } catch (IOException e) {
            throw new RuntimeException("Erreur lors de la lecture de userdata.sh", e);
        }
    }
}
