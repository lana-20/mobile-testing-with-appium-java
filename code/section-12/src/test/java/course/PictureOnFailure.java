package course;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

class PictureOnFailure implements AfterTestExecutionCallback {

    @Override
    public void afterTestExecution(ExtensionContext context) throws Exception {
        if (context.getExecutionException().isPresent() && context.getRequiredTestInstance() instanceof PhoneTest test) {
            var picture = Path.of("target", "failed-" + context.getRequiredTestMethod().getName() + ".png");
            Files.write(picture, test.phone.getScreenshotAs(org.openqa.selenium.OutputType.BYTES));
            System.out.println("Picture: " + picture);
        }
    }
}
