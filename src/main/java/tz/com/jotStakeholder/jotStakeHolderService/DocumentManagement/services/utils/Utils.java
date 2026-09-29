package tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.services.utils;

import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Admission;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.AppealNotice;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.ReplySubmission;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;

public class Utils {
    public static String generateUniqueFileName() {
        String date = new SimpleDateFormat("yyyyMMdd").format(new Date());
        String uuid = UUID.randomUUID().toString();
        return date + uuid.replace("-", "");
    }
    public static String generateUniqueFileName(String ext) {
        String date = new SimpleDateFormat("yyyyMMdd").format(new Date());
        String uuid = UUID.randomUUID().toString();
        if(!ext.startsWith(".")){
            ext = "."+ext;
        }
        return date + uuid.replace("-", "")+ext;
    }

    public static String generateUniqueFileNames(String ext, Admission admission) {

        String timestamp = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());

        String reference = admission != null && admission.getReference() != null
                ? admission.getReferenceNumber()
                : "NOREF";

        if (!ext.startsWith(".")) {
            ext = "." + ext;
        }

        String shortUuid = UUID.randomUUID().toString().substring(0, 8);

        return timestamp + "_" + reference + "_" + shortUuid + ext;
    }

    public static String generateUniqueCoaFileNames(String ext, AppealNotice notice) {

        String timestamp = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());

        String reference = notice != null && notice.getAppealReference() != null
                ? notice.getReferenceNumber()
                : "NOREF";

        if (!ext.startsWith(".")) {
            ext = "." + ext;
        }

        String shortUuid = UUID.randomUUID().toString().substring(0, 8);

        return timestamp + "_" + reference + "_" + shortUuid + ext;
    }

    public static String genericGenerateUniqueFileNames(String ext, String reference) {

        String timestamp = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());

        String ref = (reference != null && !reference.isBlank())
                ? reference
                : "NOREF";

        if (!ext.startsWith(".")) {
            ext = "." + ext;
        }

        String shortUuid = UUID.randomUUID().toString().substring(0, 8);

        return timestamp + "_" + ref + "_" + shortUuid + ext;
    }

    public static String generateSubUniqueFileNames(String ext, ReplySubmission replySubmission) {

        String timestamp = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());

        String reference = replySubmission != null && replySubmission.getCaseReference() != null
                ? replySubmission.getCaseReference()
                : "NOREF";

        if (!ext.startsWith(".")) {
            ext = "." + ext;
        }

        String shortUuid = UUID.randomUUID().toString().substring(0, 8);

        return timestamp + "_" + reference + "_" + shortUuid + ext;
    }
}
