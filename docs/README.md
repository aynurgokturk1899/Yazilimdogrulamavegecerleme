# Jenkins #4 · 27 Aralık 2026

**SUCCESS** · [Test edilen sürüm](https://github.com/aynurgokturk1899/Yazilimdogrulamavegecerleme/commit/ec9059d3975ddcdb05ad3603db730200aec516e6) · [Konsoldan seçilen satırlar](jenkins/console-output.txt)

![27 birim, 5 entegrasyon, 5 Selenium ve 8 AI testi geçti](jenkins/pipeline-success.png)

Jenkins uygulamayı paketledi ve testlerden sonra JAR dosyasını geçici test ortamında çalıştırdı. [Dağıtım kontrolü](deployment/deploy-report.txt) giriş ve kayıt sayfalarıyla oturumsuz kullanıcı yönlendirmesini doğruladı.

## Test sonuçları

[Allure özeti](allure/summary.json) ve [test süreleri](allure/suites.csv) 37 JUnit testini kapsar. [AI ajanı raporunda](ai-agent/agent-report.json) ayrıca 8 senaryonun beklenen ve alınan yanıtları bulunur.

<details><summary>37 JUnit testini incele</summary>

| Sınıf | Test | Süre (ms) |
|---|---|---:|
| application.ApplicationTest | logoutRevokesDashboardAccessForSameClient | 47 |
| application.ApplicationTest | opensGameRoom | 1874 |
| application.ApplicationTest | redirectsAnonymousVisitors | 18 |
| application.ApplicationTest | rendersRolePages | 2544 |
| application.ApplicationTest | rendersThymeleafForms | 29 |
| application.BrowserE2E | anonymousVisitorIsRedirectedToLogin | 2317 |
| application.BrowserE2E | duplicateUsernameWithDifferentPhoneIsRejected | 3435 |
| application.BrowserE2E | patientOpeningDoctorPanelReturnsToPatientDashboard | 6767 |
| application.BrowserE2E | patientRegistersSignsInChecksPlanAndSignsOut | 2619 |
| application.BrowserE2E | wrongPasswordDoesNotCreateSession | 3959 |
| service.GameFlowTest | duplicateCorrectGuessDoesNotEndRoundEarly | 6 |
| service.GameFlowTest | firstPlayerDrawsFirst | 5 |
| service.GameFlowTest | guestCannotOpenLobbyOrJoinByCode | 137 |
| service.GameFlowTest | joiningExistingRoomDoesNotCreateDuplicate | 2647 |
| service.LoginServiceTest | dietitianOpensDietitianPanel | 3 |
| service.LoginServiceTest | doctorOpensDoctorPanel | 2 |
| service.LoginServiceTest | logoutInvalidatesSessionAndClearsCachedUser | 2 |
| service.LoginServiceTest | patientOpensDashboard | 8 |
| service.LoginServiceTest | successfulLoginChangesExistingSessionId | 5 |
| service.LoginServiceTest | unknownUserShowsError | 5 |
| service.LoginServiceTest | wrongPasswordShowsError | 3 |
| service.MealServiceTest | noPatientMeansNoWrite | 4 |
| service.MealServiceTest | saveLinksMealToPatientAndDietitianAndResetsForm | 9 |
| service.MealServiceTest | selectedPatientTakesPriorityOverSignedInUser | 2 |
| service.MealServiceTest | signedInPatientGetsOwnMealsWhenNoPatientIsSelected | 6 |
| service.MedicationPlanServiceTest | initLoadsSignedInPatientsOwnSchedule | 4 |
| service.MedicationPlanServiceTest | loadingPatientFetchesTheirSchedule | 1 |
| service.MedicationPlanServiceTest | missingScheduleProducesEmptyList | 1 |
| service.MedicationPlanServiceTest | mondayIncludesOnlyMatchingDaysIgnoringCase | 2 |
| service.PlanAssistantTest | acceptsExactlyTwoHundredCharactersButRejectsOneMore | 5 |
| service.PlanAssistantTest | access | 6 |
| service.PlanAssistantTest | meals | 27 |
| service.PlanAssistantTest | medicationDates | 7 |
| service.RegistrationServiceTest | doctorRegistrationIgnoresPatientSelections | 4 |
| service.RegistrationServiceTest | duplicateRegistrationShowsErrorWithoutWriting | 2 |
| service.RegistrationServiceTest | newPatientConnectsToBothSelectedSpecialists | 5 |
| service.RegistrationServiceTest | patientCanRegisterWithoutSelectingSpecialists | 3 |

</details>

## Kod kapsamı

![JaCoCo kapsam oranları](jenkins/test-results.png)

[JaCoCo sınıf verileri](jacoco/jacoco.csv) üzerinden her ölçüt için kapsanan değerlerin toplamı, kapsanan ve kaçırılan değerlerin toplamına bölündü.

Bu kayıt yalnızca Jenkins #4 çalışmasına aittir. Grafikler arşivdeki sonuçlardan üretildi. Konsol alıntısı aşamaları ve sonuçları içerir. Yerel yollar ve ortam ayrıntıları çıkarıldı.
